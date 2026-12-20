# JWT Reading Assignment — Notes

**Ticket:** #933 — What is inside the Google ID token (JWT, signatures, integrity)
**Author:** Isam Ali
**Date:** 2026-12-20

> ⚠️ **Safety:** My real ID token contains my name and email and is a live credential for about an hour. It is **never** pasted into this repo, Slack, or the PR. Screenshots have my personal details blurred. The worked values below use placeholders.

I read in the order the hints suggested: **hashing → RSA keys → digital signatures → JWT**, because the JWT signature only makes sense once the first three are clear. In these notes I kept the JWT structure first (topic 1) only to match the ticket layout, but I actually studied it last.

---

## Part 1: Reading

### 1. JWT structure

**Sources:**
- https://jwt.io/introduction
- RFC 7519 (JSON Web Token): https://datatracker.ietf.org/doc/html/rfc7519
- RFC 4648 (Base64 / Base64URL): https://datatracker.ietf.org/doc/html/rfc4648#section-5

**The three parts of a JWT, and what is in each.**
A JWT is one long string made of three parts joined by dots: `header.payload.signature`. Each part on its own is Base64URL text.
- **Header** — a small JSON object that describes the token itself: what type it is and how it was signed (the algorithm and which key).
- **Payload** — a JSON object holding the **claims**, i.e. the facts the token is asserting (who issued it, who it is about, who it is for, when it expires, and extra info like email and name).
- **Signature** — the bytes that prove the header and payload were produced by the issuer and have not been changed. It is computed over the *already-encoded* `header.payload` string using the algorithm named in the header.

**What Base64URL is, and why it does not hide data.**
Base64URL is just an *encoding*: a reversible way to represent arbitrary bytes using only URL-safe characters (`A–Z`, `a–z`, `0–9`, `-`, `_`, usually with the `=` padding dropped). It is the normal Base64 alphabet with `+`→`-` and `/`→`_` so the value is safe inside URLs and HTTP headers. It uses **no key and no secret**, so anyone can reverse it instantly. Encoding changes the *representation* of data, not its *secrecy*. Encryption needs a key and is designed so that without the key you cannot recover the data; Base64URL has neither. That is why the header and payload of a JWT are fully readable by anyone who holds the token — "encoded" is **not** "encrypted".

**What a claim is, and five registered claims.**
A **claim** is a single statement (a name/value pair) inside the payload that the issuer asserts to be true, e.g. `"exp": 1765875600`. RFC 7519 defines a set of *registered* claim names that have an agreed meaning:
- `iss` (**issuer**) — who created and signed the token (for Google: `https://accounts.google.com`).
- `sub` (**subject**) — who the token is about; a stable unique ID for the user. It stays the same across logins, unlike email which a user can change.
- `aud` (**audience**) — who the token is intended for. For a Google ID token this is my app's OAuth **client ID**. My app must reject the token if `aud` is not my client ID.
- `exp` (**expiration time**) — a Unix timestamp after which the token must be rejected.
- `iat` (**issued at**) — a Unix timestamp of when the token was created.
- (also `nbf` = *not before*, and `jti` = a unique token ID.)

**What `alg` and `kid` mean in the header.**
- `alg` — the **algorithm** used to create/verify the signature, e.g. `RS256`. The verifier uses this to know *how* to check the signature. (A verifier should only accept the algorithm it expects; blindly trusting `alg` — e.g. accepting `none` — is a classic JWT attack.)
- `kid` — the **key ID**. The issuer may sign with one of several keys and rotate them over time. `kid` tells the verifier *which* public key to pick from the issuer's key set (JWKS) to check this particular token.

---

### 2. Hashing and SHA-256

**Sources:**
- NIST FIPS 180-4 (Secure Hash Standard): https://csrc.nist.gov/pubs/fips/180-4/upd1/final
- https://en.wikipedia.org/wiki/SHA-2

**What a hash function is; what SHA-256 produces.**
A cryptographic **hash function** takes an input of any size and produces a fixed-size output (the *hash* or *digest*) that acts like a fingerprint of that input. **SHA-256** always produces **256 bits = 32 bytes**, usually shown as **64 hexadecimal characters**. The same input always gives the same digest, and even huge inputs still collapse to those 256 bits.

**Why a hash is one-way, and why it is not encryption.**
It is **one-way** because it is designed so that, given a digest, you cannot feasibly work backwards to any input that produces it (pre-image resistance), and you cannot feasibly find two different inputs with the same digest (collision resistance). It also *loses information*: infinitely many inputs map to the same 256-bit space, so there simply isn't enough output to reconstruct the input. Encryption is **two-way** and keyed — with the right key you can always get the original data back. Hashing has no key and is not meant to be reversed; it proves *"this is the same data"*, not *"keep this data secret"*.

**What "a tiny change gives a completely different hash" means.**
A good hash has the **avalanche effect**: flipping even a single bit/character of the input changes about half of the output bits, so the new digest looks totally unrelated to the old one. There is no "small change → small change" — any change is a total change. This is exactly what makes a hash a good integrity check: if one byte of a file or token changes, its hash changes, so a mismatch instantly reveals tampering. (Confirmed in Exercise D below.)

---

### 3. RSA and public/private keys

**Sources:**
- https://en.wikipedia.org/wiki/Public-key_cryptography
- https://en.wikipedia.org/wiki/RSA_(cryptosystem)

**What asymmetric cryptography is, vs symmetric.**
- **Symmetric** crypto uses **one shared secret key** for both operations (encrypt/decrypt, or MAC create/verify). Everyone who needs to verify must also hold the secret — and anyone holding it can also *forge*. Sharing that one secret safely with many parties is the hard problem.
- **Asymmetric** crypto uses a **key pair**: a **private key** (kept secret by the owner) and a **public key** (freely shared) that are mathematically linked. What one key does, only the *other* key can reverse. You never have to share the secret half, which is what makes it work at internet scale.

**In RSA signing, what each key is for.**
- The **private key** is used by the issuer to **create (sign)** the signature. Only the holder of the private key can produce a signature that verifies.
- The **public key** is used by everyone else to **verify** the signature. It can confirm a signature is genuine but cannot create one.

**Why Google can publish its public keys safely.**
Because the public key can only *verify*, never *sign*. Giving the whole world the public key lets anyone **check** Google's tokens, but it gives no one the ability to **forge** one — that still requires the private key, which Google never releases. Publishing the public key is the whole point: it is how any app on earth can independently verify a Google-issued token without contacting Google.

---

### 4. Digital signatures

**Sources:**
- https://en.wikipedia.org/wiki/Digital_signature
- RFC 7518 (JSON Web Algorithms, defines `RS256`/`HS256`): https://datatracker.ietf.org/doc/html/rfc7518#section-3.1

**What a digital signature is, and the steps.**
A digital signature is a value that proves a message came from the holder of a specific private key **and** has not been altered. For `RS256` the steps are:
1. **Sign (issuer):** compute a SHA-256 **hash** of the data (here the `header.payload` string), then transform that hash with the **private key** (RSA). The result is the signature, appended as the third part of the JWT.
2. **Verify (receiver):** independently compute the SHA-256 hash of the received `header.payload`, then use the issuer's **public key** on the signature to check it corresponds to that hash. If they match, the signature is valid: the data is unchanged *and* it was signed by the private-key holder. If even one byte changed, the receiver's hash differs and verification fails.

**What `RS256` means.**
It is the two ideas above combined: **RS** = **RSA** signatures, **256** = **SHA-256** as the hash. So `RS256` = "hash with SHA-256, sign/verify with RSA". (It's asymmetric: private key signs, public key verifies.)

**`HS256` vs `RS256`; which Google uses and why.**
- `HS256` = **HMAC with SHA-256** — *symmetric*. One shared secret both makes and checks the signature. Anyone who can verify can also forge, because they hold the same secret.
- `RS256` = **RSA with SHA-256** — *asymmetric*. Private key signs, public key only verifies.
- **Google uses `RS256`** for ID tokens. This is the right choice when *many different apps* must verify the token: Google keeps the one private key, and every app verifies with the freely published public key. Google never has to share a secret with each app, and no app can forge a token. With `HS256` Google would need a shared secret with every app, and any of those apps (or a leak) could mint fake tokens.

---

### 5. Integrity in information security

**Sources:**
- https://en.wikipedia.org/wiki/Information_security#Key_concepts (CIA triad)
- https://csrc.nist.gov/glossary/term/integrity

**The CIA triad, with an everyday example of each.**
- **Confidentiality** — only authorised people can read the data. *Example:* my bank statement is behind a password so only I can see it.
- **Integrity** — data cannot be changed without detection; it stays accurate and complete. *Example:* a signed contract where any later edit would be obvious.
- **Availability** — the data/service is there when authorised users need it. *Example:* the ATM is up so I can withdraw cash when I need to.

**What integrity means, and which part of a JWT protects it.**
Integrity means you can trust the data has not been tampered with (and, with signatures, that it came from who it claims). In a JWT the **signature** protects integrity: it is computed over the header and payload, so any change to either breaks verification. The header/payload themselves are just readable encoded JSON — they provide no protection on their own.

**Does the signature protect confidentiality? What must never go in the payload?**
**No.** A standard signed JWT (JWS) is signed, not encrypted. The payload is only Base64URL — anyone with the token can read every claim. The signature stops *tampering*, not *reading*. Therefore you must **never put secrets in the payload**: no passwords, no API keys/tokens, no card or bank numbers, no government IDs, no truly sensitive personal data. If you need the contents hidden, you need encryption (JWE), which is out of scope here.

**Attacker changes `"email"` to someone else's and sends the token.**
When my app verifies the token it re-hashes the (now modified) `header.payload` and checks it against the signature using Google's public key. Because the payload changed, the computed hash no longer matches the signature, so **verification fails and my app rejects the token.** The attacker cannot fix the signature to match the new payload, because producing a valid signature requires Google's **private key**, which they do not have. This is integrity in action: the tamper is detected, so the forged email is never trusted.

---

## Part 2: Hands-on with my own ID token

> I signed in with Google on my own app from #930/#932 and copied the **ID token** (three dot-separated parts; its payload has my email — not the access token). I pasted it into https://jwt.io. I keep the raw token out of this repo.

### Exercise A: Decode my token

**Header fields**

| Field | My value (example) | Meaning |
|---|---|---|
| `alg` | `RS256` | Signature algorithm: SHA-256 hash signed with RSA. Tells the verifier how to check the signature. |
| `kid` | `<key id string>` | Key ID: which of Google's published public keys to use to verify this token. |
| `typ` | `JWT` | The token's type/media type is a JWT. |

> **TODO (fill from my real token):** paste my header's actual `kid` value here (the `kid` is not a secret — it just names Google's public key).

**Payload claims** — every claim in my token, with my email/name replaced:

| Claim | My value (redacted) | Meaning |
|---|---|---|
| `iss` | `https://accounts.google.com` | Issuer — Google signed this token. |
| `azp` | `<my client id>` | Authorized party — the client the token was issued to (my app's OAuth client ID). |
| `aud` | `<my client id>` | Audience — who the token is for. My app must check this equals my client ID. |
| `sub` | `<long numeric user id>` | Subject — stable unique Google user ID for me. |
| `email` | `me@example.com` *(redacted)* | My Google account email. |
| `email_verified` | `true` | Google has verified I own that email. |
| `at_hash` | `<hash string>` | Access-token hash — binds this ID token to the access token issued alongside it. |
| `name` | `Isam Ali` *(redacted)* | My full display name. |
| `given_name` | `Isam` *(redacted)* | My first name. |
| `family_name` | `Ali` *(redacted)* | My last name. |
| `picture` | `<url>` | URL of my Google profile picture. |
| `locale` | `en` | My account language/locale (may be absent). |
| `iat` | `<unix seconds>` | Issued-at time (when the token was created). |
| `exp` | `<unix seconds>` | Expiry time (after this, reject the token). |

> **TODO (fill from my real token):** My token may have a slightly different set of claims (e.g. `hd` if it were a Workspace account, or `nonce`). I will list **exactly** the claims my token shows and delete rows it doesn't have, so every claim present is explained.

**`iat`/`exp` converted to dates, and lifetime**

Convert the Unix seconds to a readable time (UTC) with either tool:

```powershell
# PowerShell
[DateTimeOffset]::FromUnixTimeSeconds(<iat>).UtcDateTime
[DateTimeOffset]::FromUnixTimeSeconds(<exp>).UtcDateTime
```
```bash
# Git Bash
date -u -d @<iat>
date -u -d @<exp>
```

> **TODO (fill from my real token):**
> - `iat` = `<unix>` → `<YYYY-MM-DD HH:MM:SS UTC>`
> - `exp` = `<unix>` → `<YYYY-MM-DD HH:MM:SS UTC>`
> - **Lifetime = exp − iat.** Google ID tokens are normally valid for **1 hour (3600 seconds)**; I will confirm the exact difference from my own values.

---

### Exercise B: Check the signature

1. Google's public keys (JWKS): https://www.googleapis.com/oauth2/v3/certs
2. In that JSON there are usually two or more keys (Google rotates them). I find the key whose **`kid` matches the `kid` in my token's header**.
3. I give that public key to the jwt.io verifier and confirm it shows **signature verified / valid**.
4. **Screenshot:** [`screenshots/exercise-b-verified.png`](screenshots/exercise-b-verified.png) — jwt.io showing *Signature Verified* (my personal details blurred).

> **TODO:** capture the verified screenshot after matching the `kid`. If jwt.io says invalid *before* I change anything, it's almost always because I picked the wrong key — recheck that the JWKS `kid` equals my token's `kid`.

**Why only the public key is needed (never the private key).**
Verification only needs to *check* the signature, and checking is exactly what the **public key** does. Google's private key is only needed to **create** the signature, which Google already did. I (and every other app) only ever *verify*, so the freely published public key is enough — and that is safe, because the public key cannot be used to forge a token.

---

### Exercise C: Break the integrity on purpose

1. In jwt.io I changed **one** character in the **payload** (e.g. one letter of my `name`).
2. The verifier now shows **signature invalid**.
3. **Screenshot:** [`screenshots/exercise-c-failed.png`](screenshots/exercise-c-failed.png) — jwt.io showing the *failed* signature (details blurred).

**Why it failed (2–3 sentences):**
Google created the signature by taking a **hash** of the original header and payload and signing that hash with its **private key**. When I changed one character of the payload, its hash changed completely, so it no longer matches the value protected by the **signature** — and jwt.io, checking with Google's **public key**, reports the signature as invalid. This is **integrity**: any tampering is detected, and I cannot produce a matching signature without Google's private key, which I don't have.

---

### Exercise D: See SHA-256 for yourself

Computed with `sha256sum` (no trailing newline, i.e. `printf '%s' "..." | sha256sum`):

| Input | SHA-256 |
|---|---|
| `Red Stack` | `f7331cf8c90ed4e3b50500bf64974033c06472a3cd4b2d02faefb7bf5170d31d` |
| `red Stack` | `add307b75fa9b6e82cfcdc2d817d56f0a09b458c93e3cd8dfab4c46b2b29c9a5` |

**Answer:** The only difference in the input is one character's case (`R` → `r`), yet the two hashes share **essentially no characters in the same positions** — they are completely different, both still exactly 64 hex characters (256 bits). This is the avalanche effect: a tiny input change produces a totally different digest. That is exactly why a hash is good for checking **integrity** — the smallest alteration to data is immediately visible as a different hash, so tampering cannot slip through unnoticed.

> Reproduce:
> ```bash
> printf '%s' "Red Stack" | sha256sum
> printf '%s' "red Stack" | sha256sum
> ```
> ```powershell
> # PowerShell equivalent (hashes a file; create one with the exact bytes, no newline)
> [System.BitConverter]::ToString([System.Security.Cryptography.SHA256]::Create().ComputeHash([Text.Encoding]::UTF8.GetBytes("Red Stack"))).Replace("-","").ToLower()
> ```

---

## Diagram — sign with private key, verify with public key

```
                 GOOGLE (issuer)                              MY APP (verifier)
        ┌──────────────────────────────┐            ┌──────────────────────────────────┐
        │  header + payload (JSON)      │            │  received: header.payload.signature│
        │            │                  │            │            │                      │
        │            ▼                  │            │            ▼                      │
        │    SHA-256 hash               │            │     SHA-256 hash of received       │
        │            │                  │            │       header.payload               │
        │            ▼                  │   token    │            │                      │
        │  sign hash with  PRIVATE KEY  │ ─────────► │  check signature with PUBLIC KEY   │
        │            │  (secret, Google  │            │        (published JWKS)            │
        │            ▼   only)          │            │            │                      │
        │   = signature (3rd part)      │            │   match? ──► VALID (untampered)    │
        └──────────────────────────────┘            │   no?    ──► INVALID (tampered /    │
                                                     │                 wrong key)          │
                                                     └──────────────────────────────────┘

  Private key  = can CREATE signatures (kept secret by Google)
  Public key   = can only VERIFY signatures (safe to publish to the whole world)
```

---

## Questions I still have

- The token also carries an **access token** alongside the ID token, and the ID token has an `at_hash` claim. I understand the ID token is for *me to learn who the user is*, and the access token is for *calling Google APIs* — I'd like to confirm exactly how `at_hash` is used to bind the two.
- Google rotates its signing keys. I'd like to know the practical cadence and how a real backend should **cache the JWKS** (and when to refetch on an unknown `kid`) rather than hitting the certs URL on every request.
