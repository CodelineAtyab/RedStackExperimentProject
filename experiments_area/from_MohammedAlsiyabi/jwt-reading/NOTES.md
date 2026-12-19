# JWT Reading Notes (Ticket #933)

> ⚠️ No real token is stored in this file. Personal values are replaced with `<redacted>`.

**Reading order I followed:** hashing → RSA keys → digital signatures → JWT → integrity (as the hint suggests).

```
          Google (has the PRIVATE key)                     My app (has only the PUBLIC key)
  ┌─────────────────────────────────────┐          ┌──────────────────────────────────────────┐
  │ header.payload                      │          │ header.payload  ──SHA-256──► hash A       │
  │   │                                 │          │ signature ──RSA verify(public key)──►     │
  │   ▼ SHA-256                         │  token   │                               hash B      │
  │ hash ──RSA sign(private key)──► sig │ ───────► │ hash A == hash B ?  → valid / invalid     │
  │ token = header.payload.sig          │          │ (public key fetched from Google's JWKS    │
  └─────────────────────────────────────┘          │  by matching the kid)                     │
                                                   └──────────────────────────────────────────┘
```

---

## Part 1: Reading

### 1. JWT structure

**Sources:** https://jwt.io/introduction · https://datatracker.ietf.org/doc/html/rfc7519 · https://datatracker.ietf.org/doc/html/rfc7515 (JWS) · https://datatracker.ietf.org/doc/html/rfc4648#section-5 (Base64URL)

**What are the three parts of a JWT, and what is in each one?**
A JWT looks like `xxxxx.yyyyy.zzzzz`.
1. **Header** – a small JSON object that describes the token itself: what type it is (`typ`) and how it was signed (`alg`, `kid`).
2. **Payload** – a JSON object with the **claims**, i.e. the actual information: who issued the token, who it is for, who the user is, and when it expires.
3. **Signature** – the result of signing `base64url(header) + "." + base64url(payload)` with a key. It is what lets a receiver prove that the first two parts were made by the issuer and were not changed.

**What is Base64URL encoding, and why is it not a way to hide data?**
Base64 turns any bytes into text using 64 "safe" characters (A–Z, a–z, 0–9 and two symbols). Base64**URL** is the same idea but uses `-` and `_` instead of `+` and `/`, and drops the `=` padding, so the result can be put in a URL or an HTTP header without breaking anything. It is only a change of format, not a secret: there is no key, the rules are public, and anyone can reverse it in one step (jwt.io does it instantly, so does `base64 -d`). So the header and payload of a JWT are readable by anyone who has the token.

**What is a claim? Five+ registered claims:**
A claim is one piece of information in the payload, written as a name/value pair (e.g. `"email": "a@b.com"`). RFC 7519 defines some "registered" claim names that everyone agrees on:

| Claim | Name | Meaning |
|---|---|---|
| `iss` | Issuer | Who created and signed the token (for Google: `https://accounts.google.com`). |
| `sub` | Subject | Who the token is about – a unique, never-changing ID for the user. |
| `aud` | Audience | Who the token is meant for. For an ID token it is my app's OAuth client ID. My app must reject a token whose `aud` is not mine. |
| `exp` | Expiration time | After this time (Unix seconds) the token must not be accepted. |
| `iat` | Issued at | When the token was created (Unix seconds). |
| `nbf` | Not before | The token must not be accepted before this time. |
| `jti` | JWT ID | A unique ID for this one token, useful to stop the same token being reused. |

**What does `alg` mean? What does `kid` mean?**
- `alg` (algorithm) says which algorithm was used to make the signature, e.g. `RS256` or `HS256`. The receiver uses it to know how to check the signature (but a safe app only accepts the algorithm it expects, it does not blindly trust this field).
- `kid` (key ID) says **which key** was used to sign. An issuer like Google has several keys at once (they rotate them), so `kid` tells my app which public key from Google's key set to use for checking.

---

### 2. Hashing and SHA-256

**Sources:** https://csrc.nist.gov/pubs/fips/180-4/upd1/final (FIPS 180-4, Secure Hash Standard) · https://en.wikipedia.org/wiki/SHA-2 · https://en.wikipedia.org/wiki/Cryptographic_hash_function

**What is a hash function? What does SHA-256 produce?**
A hash function takes input of any size and turns it into a fixed-size "fingerprint". The same input always gives the same output. SHA-256 always produces **256 bits = 32 bytes**, which is usually shown as **64 hexadecimal characters**, no matter if the input is one letter or a whole film.

**Why is a hash one way? Why is it not the same as encryption?**
Hashing throws information away: infinite possible inputs are squeezed into a fixed 256-bit output, so the original cannot be "calculated back". The only way to find an input for a given hash is to guess inputs and hash them, which for SHA-256 is practically impossible. Encryption is different: it is designed to be **reversed** by whoever has the key (encrypt → decrypt gives back the original). A hash has no key and no "un-hash". Encryption protects secrecy; hashing gives a fingerprint to check that data is the same.

**What does "a tiny change in the input gives a completely different hash" mean?**
This is called the **avalanche effect**. Changing just one bit of input changes roughly half of the output bits, in a way that looks random. So you cannot tell from two hashes whether the inputs were "almost the same" – any change at all gives a totally new fingerprint. (See Exercise D: `Red Stack` vs `red Stack`.)

---

### 3. RSA and public/private keys

**Sources:** https://datatracker.ietf.org/doc/html/rfc8017 (PKCS #1: RSA) · https://en.wikipedia.org/wiki/Public-key_cryptography · https://en.wikipedia.org/wiki/RSA_(cryptosystem)

**What is asymmetric cryptography? How is it different from symmetric?**
- **Symmetric**: one shared secret key does everything. Both sides must have the same key, so the key must be shared secretly, and anyone who has it can do everything the other side can.
- **Asymmetric**: each party has a **key pair** – a **private key** kept secret and a **public key** that can be given to anyone. The two keys are mathematically linked, but you cannot work out the private key from the public key. What one key does, only the other key can check/undo.

**In RSA signing, what is the private key used for and what is the public key used for?**
- **Private key → create the signature.** Only the owner (Google) can sign.
- **Public key → verify the signature.** Anyone can check that a signature was made by the matching private key.
(For encryption it is the other way round: public key encrypts, private key decrypts. For signing: private signs, public verifies.)

**Why can Google publish its public keys for the whole world, and it is still safe?**
Because the public key can only **verify** signatures, it cannot **create** them. Getting the private key back from the public key would mean factoring a huge number (2048 bits for Google's keys), which nobody can do with today's computers. So publishing the public key helps everyone check Google's tokens but gives nobody the power to fake them.

---

### 4. Digital signatures

**Sources:** https://en.wikipedia.org/wiki/Digital_signature · https://datatracker.ietf.org/doc/html/rfc7518#section-3 (JWA – `HS256`, `RS256`) · https://developers.google.com/identity/openid-connect/openid-connect#validatinganidtoken

**What is a digital signature? Steps:**
A digital signature is a value attached to data that proves **who** made the data and that it was **not changed**.
1. **Sender (Google)** hashes the data: `hash = SHA-256(header.payload)`.
2. Sender **signs the hash with its private key** → this is the signature.
3. Sender sends the data + signature together (`header.payload.signature`).
4. **Receiver (my app)** hashes the received `header.payload` itself with SHA-256.
5. Receiver uses the sender's **public key** to check the signature against that hash. If they match → valid: the data came from the private-key owner and is unchanged. If not → reject.

**What does `RS256` mean?**
**RS** = **R**SA **S**ignature (RSASSA-PKCS1-v1_5) and **256** = **SHA-256**. So it is "hash with SHA-256, then sign the hash with an RSA private key" – the two things from topics 2 and 3 put together.

**`HS256` vs `RS256`; which does Google use and why?**
- `HS256` = **H**MAC with SHA-256. It is **symmetric**: the same secret is used to make and to check the signature. Anyone who can check a token can also create one.
- `RS256` is **asymmetric**: only the private-key owner can create; anyone with the public key can check.

Google uses **RS256** for its ID tokens. That makes sense because thousands of different apps need to check Google's tokens. With HS256 Google would have to give its secret to every app, and then any one of those apps (or anyone who steals the secret from one of them) could forge tokens for every user. With RS256, Google keeps the private key to itself and just publishes the public keys at its JWKS URL.

---

### 5. Integrity in information security

**Sources:** https://csrc.nist.gov/glossary/term/integrity · https://csrc.nist.gov/glossary/term/confidentiality · https://www.techtarget.com/whatis/definition/Confidentiality-integrity-and-availability-CIA · https://datatracker.ietf.org/doc/html/rfc7519#section-12 (Security considerations)

**What is the CIA triad? One everyday example of each.**
- **Confidentiality** – only the right people can read the information. *Example:* my bank statement can only be seen after I log in to my own account.
- **Integrity** – information is correct and has not been changed without permission. *Example:* the amount on a bank transfer cannot be changed from 10 OMR to 1000 OMR on the way.
- **Availability** – the information/system is there when it is needed. *Example:* the ATM works at night when I need cash.

**What does integrity mean? Which part of a JWT protects it?**
Integrity means you can trust the data is exactly what the creator made – nothing added, removed or changed. In a JWT, the **signature** protects integrity (of both header and payload).

**Does a JWT signature protect confidentiality? What must you never put in a payload?**
No. A signed JWT (JWS) is only **signed**, not **encrypted**. The payload is just Base64URL, so anyone who gets the token can read it. The signature only stops people from **changing** it, not from **reading** it. So never put secrets in a JWT payload: passwords, API keys / client secrets, card or bank numbers, national ID numbers, or any sensitive personal data you would not want a stranger to read. (If you really need hidden content you need encryption, i.e. JWE – not part of this task.)

**An attacker changes `"email"` in the payload and sends the token. What happens?**
My app (Spring Security, in our case) recomputes the SHA-256 hash of the received `header.payload`. Because the payload changed, the hash is completely different (avalanche effect). The signature is still the old one Google made for the **original** payload, so the RSA check with Google's public key fails. The app rejects the token (Spring returns an authentication error / 401) and the attacker is not logged in. The attacker cannot make a new valid signature because that needs Google's **private key**, which they do not have.

---

## Part 2: Hands-on with my own ID token

### Exercise A: Decode my token

> TODO (needs my own token): sign in on my app, copy the ID token, paste into jwt.io, fill in the values below. Explanations are already written.

**Header**

| Field | My value | Meaning |
|---|---|---|
| `alg` | `RS256` | Signed with RSA + SHA-256. |
| `kid` | `<fill in>` | ID of the Google key that signed this token; used to find the matching public key in the JWKS. |
| `typ` | `JWT` | The token type is JWT. |

**Payload** (my token may not have every row; delete rows that are not there, add any that are)

| Claim | My value | Meaning |
|---|---|---|
| `iss` | `https://accounts.google.com` | Issuer – Google created and signed it. |
| `azp` | `<my client id>` | Authorized party – the client the token was issued to (my app). |
| `aud` | `<my client id>` | Audience – the token is meant for my app; other apps must reject it. |
| `sub` | `<redacted>` | Google's unique, permanent ID for my account. Use this (not email) as the user's ID. |
| `email` | `<redacted>@gmail.com` | My email address (requested by the `email` scope). |
| `email_verified` | `true` | Google has confirmed I own this email. |
| `at_hash` | `<fill in>` | Hash of the access token issued alongside – lets the app check the access token belongs with this ID token. |
| `nonce` | `<fill in>` | Random value my app (Spring Security) sent at login; it must come back the same, which stops replay attacks. |
| `name` | `<redacted>` | My full name (from the `profile` scope). |
| `picture` | `<redacted URL>` | Link to my profile photo. |
| `given_name` | `<redacted>` | First name. |
| `family_name` | `<redacted>` | Last name. |
| `iat` | `<number>` | Issued at (Unix seconds). |
| `exp` | `<number>` | Expires at (Unix seconds). |
| `hd` | *(only for Google Workspace accounts)* | Hosted domain of the user's organisation. |

**Times** (convert with `date -d @<number>` in Git Bash or https://www.epochconverter.com)
- `iat` = `<number>` → `<date and time, Asia/Muscat>`
- `exp` = `<number>` → `<date and time, Asia/Muscat>`
- Lifetime = `exp − iat` = `<3600>` seconds = **`<1 hour>`**

### Exercise B: Check the signature

> TODO (needs my own token): open https://www.googleapis.com/oauth2/v3/certs, find the key whose `kid` equals my header's `kid`, paste that JWK (the whole `{ ... }` object) into jwt.io's public-key box, screenshot the "Signature Verified" result with personal details blurred.

![Verified signature](screenshots/signature-verified.png)

**Why do I only need Google's public key?**
Checking a signature only needs the key that **verifies**, which is the public key. The private key is only for **creating** signatures. If my app needed the private key, Google would have to give its signing secret to every app, and then anyone could forge tokens. Keeping signing (private) and checking (public) separate is the whole point of RS256.

### Exercise C: Break the integrity on purpose

> TODO: in jwt.io change one letter of `name`, screenshot the "Invalid Signature" result (blurred).

![Failed signature](screenshots/signature-invalid.png)

**Why it failed:**
Changing one letter of the payload gives a completely different SHA-256 **hash** of `header.payload`, so it no longer matches the hash that is locked inside Google's **signature**. To make a matching signature for the new payload you need Google's **private key**, which only Google has, so the check with Google's **public key** fails. That failure is exactly how the signature protects the token's **integrity**: any change, even one character, is detected.

### Exercise D: See SHA-256 for myself

Command used (Git Bash, `-n` so no newline is added):
```bash
echo -n "Red Stack" | sha256sum
echo -n "red Stack" | sha256sum
```

| Input | SHA-256 |
|---|---|
| `Red Stack` | `f7331cf8c90ed4e3b50500bf64974033c06472a3cd4b2d02faefb7bf5170d31d` |
| `red Stack` | `add307b75fa9b6e82cfcdc2d817d56f0a09b458c93e3cd8dfab4c46b2b29c9a5` |

**How many characters are the same?** Comparing position by position, only **6 of the 64** hex characters match (positions 4, 15, 34, 46, 49, 50) – roughly what pure chance gives (64 ÷ 16 = 4 on average). There is no visible similarity even though the inputs differ only in the capital `R`.

> Note: if you hash with a trailing newline (plain `echo`, or `Get-FileHash` on a file saved with Enter at the end) you get different hashes (`59e47f53…` and `641cc4a3…`). That is the same lesson again: a single invisible `\n` changes everything.

**What does this tell me?** Because any change at all gives a totally different hash, comparing hashes is a reliable, quick way to know whether data is *exactly* the same. That is why a JWT signs the hash of the header and payload: if anything changes, the hash changes, and the signature no longer fits.

---

## Questions I still have

- How often does Google rotate its signing keys, and how does Spring Security know when to download the new JWKS? (I think it caches the keys and refetches when it sees an unknown `kid`.)
- What is the exact difference between the ID token and the access token, and when would my API check one vs the other?
- If a token is stolen before it expires, can it be "cancelled", or do we just wait for `exp`?
