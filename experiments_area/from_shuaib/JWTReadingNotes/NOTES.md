# NOTES.md: JWT reading assignment (#933)

Branch: `feature/933-shuaib-jwt-reading`

I read these in the order the hints suggested: hashing first, then RSA, then signatures, and JWT last. That order really helped. When I first looked at a JWT on jwt.io, the third part was just random letters to me. After reading about hashes and RSA, it finally made sense.

```
            Google (has the PRIVATE key)                         My app (only has Google's PUBLIC key)
  header + payload ──► SHA-256 ──► hash ──► sign with private key ──► signature
                                                                          │
  token = header.payload.signature  ─────────────────────────────────────►│
                                                                          ▼
                        my app: SHA-256(header.payload) == what the signature says? (checked with public key)
                                    yes ─► token is real and nobody touched it
                                    no  ─► reject it
```

---

## Part 1: Reading

### 1. JWT structure

**The three parts.** A JWT is just three chunks of text glued together with dots: `header.payload.signature`.
- The **header** is a small JSON that says how the token was signed (which algorithm, which key).
- The **payload** is the actual information. Each piece of info inside it is called a claim.
- The **signature** is the proof that the first two parts came from the real issuer and weren't changed on the way.

**Base64URL.** It's a way of turning bytes into "safe" text that can travel in a URL or an HTTP header without breaking anything. It's normal Base64 with two small swaps (`+` becomes `-`, `/` becomes `_`) and the `=` padding at the end is dropped. The important thing: it's just a different way of writing the same data. There's no key and no secret. Anyone can decode it in one second (jwt.io does it instantly). So it's packaging, not a lock. Same lesson as the Basic auth header in #761: encoded is not encrypted.

**Claims.** A claim is one fact in the payload, written as a name and a value, like `"email": "..."`. The registered ones from the RFC are:
- `iss` (issuer): who made the token. For Google it's `https://accounts.google.com`.
- `sub` (subject): who the token is about. Google gives every account a fixed ID number here. It never changes, even if the user changes their email, so it's the right thing to use as a user ID.
- `aud` (audience): who the token is meant for. For an ID token it's my app's client ID. If the `aud` isn't my client ID, the token was made for some other app and I must not accept it.
- `exp` (expiration): the time after which the token is dead. It's a Unix timestamp (seconds since 1 Jan 1970).
- `iat` (issued at): when the token was created, also a Unix timestamp.
- `nbf` (not before): the token isn't valid before this time. (Google doesn't put this one in ID tokens.)
- `jti` (JWT ID): a unique ID for the token, useful to stop someone replaying the same token. (Also not in Google ID tokens.)

**`alg` and `kid`.** `alg` in the header tells you which algorithm made the signature, for example `RS256`. `kid` means "key ID". Google has more than one signing key at a time and rotates them, so `kid` tells me *which* of Google's public keys I need to use to check this particular token.

Sources:
- https://jwt.io/introduction
- RFC 7519 (JWT): https://datatracker.ietf.org/doc/html/rfc7519
- RFC 7515 (JWS, for `alg` and `kid`): https://datatracker.ietf.org/doc/html/rfc7515
- RFC 4648 section 5 (Base64URL): https://datatracker.ietf.org/doc/html/rfc4648#section-5

### 2. Hashing and SHA-256

**What a hash function is.** It takes any input (one letter, or a whole movie) and turns it into a fixed-size "fingerprint". Same input always gives the same output. SHA-256 always gives **256 bits**, which is **32 bytes**, which you usually see written as **64 hex characters**.

**Why it's one way.** The hash throws information away. A huge file and a single word both end up as 64 characters, so there's no way to "unpack" the original from the fingerprint. The only way to find an input for a given hash is to guess inputs over and over, and for SHA-256 that would take longer than anyone has. That's the big difference from encryption: encryption is made to be reversed (if you have the key, you get the original back). A hash has no key and isn't meant to be reversed at all.

**"Tiny change, totally different hash".** This is called the avalanche effect. Change one letter, or even one bit, and roughly half of the output bits flip. The new hash doesn't look "close" to the old one at all. I tried this in Exercise D: `R` and `r` differ by just one bit, but the hashes look completely unrelated.

Sources:
- NIST FIPS 180-4 (Secure Hash Standard): https://csrc.nist.gov/pubs/fips/180-4/upd1/final
- NIST glossary, hash function: https://csrc.nist.gov/glossary/term/hash_function

### 3. RSA and public/private keys

**Asymmetric vs symmetric.** With symmetric crypto there's one secret, and both sides need it. It's like a house key you have to copy for everyone, so every person you give it to is a possible leak. Asymmetric crypto uses a **pair** of keys that belong together: a private key that only the owner ever has, and a public key that can be given to anyone. What one key does, only the other one can check or undo.

**In RSA signing.** The **private key** is used to *make* the signature. The **public key** is used to *check* it. So only Google can sign, but everyone can verify.

**Why Google can publish its public keys.** The public key can only *check* signatures, it can't *make* them. Working out the private key from the public key would mean factoring a giant number (thousands of bits), and nobody can do that in any reasonable time. So showing the public key to the whole world gives an attacker nothing useful. In fact it has to be public, otherwise apps like mine couldn't check Google's tokens.

Sources:
- RFC 8017 (PKCS #1, RSA): https://datatracker.ietf.org/doc/html/rfc8017
- NIST glossary, asymmetric cryptography: https://csrc.nist.gov/glossary/term/asymmetric_cryptography

### 4. Digital signatures

**What a signature is, step by step:**
1. Google takes the data (for a JWT: `header.payload`, the two Base64URL parts with the dot).
2. It hashes it with SHA-256, so now it has a short fingerprint.
3. It signs that fingerprint with its private key. The result is the signature (the third part of the JWT).
4. My app receives the token and hashes `header.payload` itself.
5. My app uses Google's public key on the signature and checks that it matches the hash I just made.
6. Match means: Google really signed it, and not one character has changed since. No match means: throw it away.

**`RS256`.** It's literally the two things above put together: **RS** = RSA signature (the PKCS#1 v1.5 kind), **256** = SHA-256 as the hash. "Hash with SHA-256, sign with RSA."

**`HS256` vs `RS256`.**
- `HS256` is HMAC with SHA-256. It uses **one shared secret** for both making and checking the signature. That means everyone who can check a token can also *create* fake ones.
- `RS256` uses the private/public key pair, so checking and creating are separated.

**Google uses `RS256`** for its ID tokens. That makes total sense: thousands of different apps need to check Google's tokens. With HS256, Google would have to hand its secret to all of them, and any one of those apps could then mint tokens that look like they came from Google. With RS256, everyone just gets the public key, and only Google can sign.

Sources:
- RFC 7518 section 3 (`alg` values like HS256 and RS256): https://datatracker.ietf.org/doc/html/rfc7518#section-3
- Google, validating an ID token: https://developers.google.com/identity/openid-connect/openid-connect#validatinganidtoken

### 5. Integrity in information security

**CIA triad**, with everyday examples:
- **Confidentiality**: only the right people can read something. Example: my bank statement is only visible after I log in to my bank app.
- **Integrity**: data isn't changed without anyone noticing. Example: a sealed medicine box. If the seal is broken, I know someone opened it.
- **Availability**: the thing works when you need it. Example: the ATM actually gives you money on a Friday night, and isn't "out of service".

**Integrity** means the data is exactly what the sender made, with nothing added, removed or changed. In a JWT, the **signature** protects integrity.

**Does the signature protect confidentiality? No.** The signature only proves nobody *changed* the token. It doesn't hide anything: the header and payload are just Base64URL, and anyone who gets the token can read them. So you must **never** put secrets in a payload: no passwords, API keys, card numbers, or private personal data the holder or anyone along the way shouldn't see. (If you really need a hidden payload, that's JWE, encrypted JWT, which is out of scope here.)

**Attacker changes the `email` claim.** The payload is now different, so when my app hashes `header.payload` it gets a completely different hash (avalanche effect). That new hash doesn't match what Google's signature says, so verification fails and the token is rejected. The attacker can't just make a new matching signature, because that needs Google's private key, and they don't have it.

Sources:
- NIST glossary, integrity: https://csrc.nist.gov/glossary/term/integrity
- NIST glossary, confidentiality: https://csrc.nist.gov/glossary/term/confidentiality
- NIST glossary, availability: https://csrc.nist.gov/glossary/term/availability

---

## Part 2: Hands-on with my own ID token

> I never commit the real token. Values below are rewritten or hidden.
>
> **Hidden values on purpose.** I didn't put anything from my real token in these notes: no `kid`, client ID, `at_hash`, `nonce` or timestamps. None of them is a password on its own, but they all come from my real credential and my own sign-in, so I kept them out of the repo. The tables still explain what every field means.
>
> **No screenshots on purpose.** I didn't add any screenshots for this ticket, for safety. The jwt.io page shows my full real ID token on one side and my name, email and Google account ID on the other. Even blurred, I didn't want any part of a real credential or my personal details in the repo. 

### Exercise A: Decode my token

I signed in on my #930 app (`PractisingReadingRequest`), copied the **ID token** (the one with three parts and my email inside, not the access token) and pasted it into jwt.io.

**Header**

| Field | My value | What it means |
|---|---|---|
| `alg` | `RS256` | signed with RSA + SHA-256 |
| `kid` | *hidden on purpose* | which Google key signed it, so I know which public key to check with |
| `typ` | `JWT` | it's a JWT |

**Payload** (personal values replaced)

| Claim | My value | What it means |
|---|---|---|
| `iss` | `https://accounts.google.com` | Google made this token |
| `azp` | *hidden on purpose* (my client ID) | "authorized party": the app that asked for the token, which is my app |
| `aud` | *hidden on purpose* (same as `azp`) | who the token is for: my app's client ID |
| `sub` | `1xxxxxxxxxxxxxxxxxxxx` | my permanent Google account ID |
| `email` | `s*****@gmail.com` | my email |
| `email_verified` | `true` | Google confirmed I own that email |
| `at_hash` | *hidden on purpose* | a short hash of the access token that came with it, so the two can be tied together |
| `nonce` | *hidden on purpose* | random value Spring sent at login and checks on the way back, to stop an old token being replayed |
| `name` | `Shuaib A*****` | my full name |
| `picture` | `https://lh3.googleusercontent.com/...` | link to my profile picture |
| `given_name` | `Shuaib` | first name |
| `family_name` | `A*****` | last name |
| `iat` | *hidden on purpose* | when the token was issued |
| `exp` | *hidden on purpose* | when it expires |

(If my token has a claim that's not in this table, I add it here.)

**Times:** I converted `iat` and `exp` on https://www.epochconverter.com (Muscat is UTC+4), but I'm not writing the exact values here, because together they show exactly when I signed in.
- How to read them: both are Unix timestamps, meaning seconds since 1 Jan 1970 UTC.
- Valid for: `exp - iat` = **3600 seconds = 1 hour**. That's the normal lifetime of a Google ID token, and after that you have to sign in again.

### Exercise B: Check the signature

1. Opened https://www.googleapis.com/oauth2/v3/certs. It had more than one key in it, because Google rotates its keys.
2. Found the one with the same `kid` as my token's header (the `kid` value is hidden on purpose).
3. Gave that key (the whole JSON object for it) to jwt.io's signature check. Result: **signature verified**. (No screenshot, for safety, see the note at the top of Part 2.)


**Why only the public key?** Checking a signature is the "everyone" side of RSA. The private key is only for *making* signatures, so only Google needs it, and it never leaves Google. If I needed the private key to check tokens, I'd also be able to make fake ones, which would break the whole thing.

### Exercise C: Break the integrity on purpose

Changed one letter in my `name` claim in the jwt.io payload and checked again. Result: **invalid signature**. (No screenshot, for safety, see the note at the top of Part 2.)


Why it failed: changing even one letter of the payload gives a completely different **hash** of `header.payload`. The **signature** was made by Google's **private key** over the *old* hash, so when jwt.io uses Google's **public key** to check it, it doesn't match the new hash anymore. That broken match is exactly how **integrity** is protected: any change gets caught, and only someone with the private key could make a valid signature again.

### Exercise D: SHA-256 for myself

Hashed with `printf 'Red Stack' | sha256sum` in Git Bash (`printf` and not `echo`, see note below):

| Input | SHA-256 |
|---|---|
| `Red Stack` | `f7331cf8c90ed4e3b50500bf64974033c06472a3cd4b2d02faefb7bf5170d31d` |
| `red Stack` | `add307b75fa9b6e82cfcdc2d817d56f0a09b458c93e3cd8dfab4c46b2b29c9a5` |

**How many characters are the same?** Only **6 out of 64** are the same in the same position, and that's pure luck: with 16 possible hex characters you'd expect about 4 to match by chance anyway. Going down to bits, **132 of the 256 bits** are different, so basically half, which is exactly the avalanche effect. And the inputs only differ in one bit: `R` is `1010010` and `r` is `1110010`.

**What this tells me:** you can't make a "small" change and hope the hash stays close. Any change, even one bit, gives a totally new fingerprint. That's why a hash is great for integrity: if the hash still matches, the data is the same, and if anything changed, it shows up right away.

**Small trap I found:** `echo 'Red Stack' | sha256sum` gives a different hash (`59e47f53...`), because `echo` adds an invisible newline at the end. Same lesson again: the newline is one extra byte, and the hash is completely different.

---

## Blockers

`No blockers`.

## Questions I still have

- Google rotates its keys. If my app cached the old public key and Google switches, how does my app know to fetch the new one? Does Spring re-download the JWKS when it sees an unknown `kid`?
- Spring checks the ID token for me during `.oauth2Login()`. Which exact checks does it do (signature, `iss`, `aud`, `exp`, `nonce`)? I'd like to find where in the code that happens.
