# NOTES - #933 JWT, Digital Signatures and Integrity

Author: Mohammed Alsiyabi
Token used: the Google ID token from my #930 app (EmpAPI, `openid profile email gmail.readonly`)

> No real token is stored anywhere in this folder. Personal details are replaced or blurred.

---

## Part 1: Reading

### 1. JWT structure

**What are the three parts of a JWT, and what is in each one?**

A JWT looks like `xxxxx.yyyyy.zzzzz`, three parts joined by dots:
1. **Header**: a small JSON object about the token itself, its type (`typ`) and how it was signed (`alg`, `kid`).
2. **Payload**: a JSON object with the **claims**, the actual information. It says who issued the token, who it is for, who the user is and when it expires.
3. **Signature**: made by signing `base64url(header) + "." + base64url(payload)` with a key. It proves the first two parts came from the issuer and were not changed.

**What is Base64URL encoding, and why is it not a way to hide data?**

Base64 turns any bytes into text using 64 "safe" characters (A-Z, a-z, 0-9 and two symbols). Base64**URL** is the same idea, but it uses `-` and `_` instead of `+` and `/` and drops the `=` padding, so the result can go in a URL or HTTP header without breaking anything. It only changes the format; it is not a secret. There is no key and the rules are public, so anyone can turn it back into the original in one step (jwt.io does it instantly). That means anyone who has a JWT can read its header and payload.

**What is a claim? Five registered claims and what each means:**

A claim is one piece of information in the payload, written as a name and value (for example `"email": "a@b.com"`). RFC 7519 "registers" some standard claim names so every system means the same thing by them:

| Claim | Meaning |
|---|---|
| `iss` | **Issuer**: who created and signed the token. For Google it is `https://accounts.google.com`. |
| `sub` | **Subject**: who the token is about, a unique ID for the user that never changes. |
| `aud` | **Audience**: who the token is meant for. For an ID token this is my app's OAuth client ID; my app must reject a token whose `aud` is not mine. |
| `exp` | **Expiration time**: after this moment (Unix seconds) the token must not be accepted. |
| `iat` | **Issued at**: when the token was created (Unix seconds). |
| `nbf` | **Not before**: the token must not be accepted before this time. |
| `jti` | **JWT ID**: a unique ID for this one token, which can be used to stop the same token being reused. |

**What does `alg` in the header mean? What does `kid` mean?**

- `alg` (algorithm) is the algorithm used to make the signature, for example `RS256` or `HS256`. The receiver uses it to know how to check the signature. A safe app only accepts the algorithm it expects and does not blindly trust this field.
- `kid` (key ID) says **which key** signed the token. Google has several signing keys at the same time because it rotates them, so `kid` tells my app which public key from Google's key set to use.

Sources:
- https://jwt.io/introduction
- https://datatracker.ietf.org/doc/html/rfc7519
- https://datatracker.ietf.org/doc/html/rfc7515
- https://datatracker.ietf.org/doc/html/rfc4648#section-5

### 2. Hashing and SHA-256

**What is a hash function? What does SHA-256 produce (how long is the output)?**

A hash function takes input of any size and turns it into a fixed-size "fingerprint". The same input always gives the same output. SHA-256 always gives **256 bits (32 bytes)**, usually shown as **64 hexadecimal characters**, whether the input is one letter or a whole film.

**Why is a hash one way? Why is it not the same as encryption?**

Hashing throws information away: endless possible inputs are squeezed into one fixed 256-bit output, so the original cannot be calculated back from the hash. The only way to find an input for a hash is to guess inputs and hash each one, which for SHA-256 is practically impossible. Encryption is the opposite: it is built to be **reversed** by whoever has the key (encrypt, then decrypt to get the original back). A hash has no key and no "un-hash". Encryption is for keeping things secret; hashing is for checking that data is exactly the same.

**What does "a tiny change in the input gives a completely different hash" mean?**

This is called the **avalanche effect**. Changing even one bit of the input changes about half of the output bits, in a way that looks random. So two hashes never show that their inputs were "almost the same"; any change gives a completely new fingerprint. Exercise D shows this.

Sources:
- https://csrc.nist.gov/pubs/fips/180-4/upd1/final
- https://en.wikipedia.org/wiki/SHA-2
- https://en.wikipedia.org/wiki/Cryptographic_hash_function

### 3. RSA and public/private keys

**What is asymmetric cryptography? How is it different from symmetric?**

- **Symmetric**: one shared secret key does everything. Both sides need the same key, it has to be shared secretly, and anyone with the key can do everything the other side can.
- **Asymmetric**: each party has a **key pair**, a **private key** that stays secret and a **public key** that anyone can have. The two keys are linked mathematically, but the private key cannot be worked out from the public key. What one key does, only the other key can check or undo.

**When signing with RSA, what is the private key used for and what is the public key used for?**

- **Private key: creates the signature.** Only the owner (Google) can sign.
- **Public key: verifies the signature.** Anyone can check that a signature was made with the matching private key.

(For encryption it works the other way: the public key encrypts and the private key decrypts. For signing, the private key signs and the public key verifies.)

**Why can Google publish its public keys and it is still safe?**

A public key can only **check** signatures; it cannot **make** them. Getting the private key from the public key would mean factoring a huge number (Google's keys are 2048-bit), which nobody can do with today's computers. So publishing the public keys lets everyone check Google's tokens without giving anyone the power to fake them.

Sources:
- https://datatracker.ietf.org/doc/html/rfc8017
- https://en.wikipedia.org/wiki/Public-key_cryptography
- https://en.wikipedia.org/wiki/RSA_(cryptosystem)

### 4. Digital signatures

**What is a digital signature? Steps: hash the data, sign the hash with the private key, the receiver checks it with the public key.**

A digital signature is a value attached to data that proves **who** made the data and that it was **not changed**.
1. **Google** hashes the data: `hash = SHA-256(header.payload)`.
2. Google **signs that hash with its private key**. The result is the signature.
3. Google sends the data and signature together: `header.payload.signature`.
4. **My app** hashes the `header.payload` it received with SHA-256 itself.
5. My app uses Google's **public key** to check the signature against that hash. If they match, the token came from Google and was not changed. If not, the token is rejected.

**What does `RS256` mean?**

**RS** stands for **R**SA **S**ignature (RSASSA-PKCS1-v1_5) and **256** for **SHA-256**. So it means "hash with SHA-256, then sign the hash with an RSA private key": topics 2 and 3 put together.

**`HS256` vs `RS256`: which one does Google use for ID tokens, and why does that make sense?**

- `HS256` is **H**MAC with SHA-256. It is **symmetric**: the same secret makes the signature and checks it, so anyone who can check a token can also create one.
- `RS256` is **asymmetric**: only the holder of the private key can create a signature, and anyone with the public key can check it.

Google uses **RS256** for ID tokens. Thousands of different apps have to check Google's tokens. With HS256, Google would have to give its secret to every one of those apps, and then any app, or anyone who stole the secret from one of them, could forge tokens for any user. With RS256, Google keeps the private key to itself and simply publishes the public keys in its JWKS.

Diagram (Google signs with the private key, my app checks with the public key):

```
        GOOGLE (has the PRIVATE key)                  MY APP / EmpAPI (has only the PUBLIC key)
 +--------------------------------------+         +----------------------------------------------+
 | header.payload                       |         | header.payload --SHA-256--> hash A           |
 |      |                               |  token  |                                              |
 |      v SHA-256                       | ------> | signature --RSA verify(public key)--> hash B |
 |    hash --RSA sign(private key)--> sig|        |                                              |
 |                                      |         | hash A == hash B ?  yes = valid, no = reject |
 | token = header.payload.sig           |         | (public key from Google's JWKS, matched by kid)|
 +--------------------------------------+         +----------------------------------------------+
```

Sources:
- https://en.wikipedia.org/wiki/Digital_signature
- https://datatracker.ietf.org/doc/html/rfc7518#section-3
- https://developers.google.com/identity/openid-connect/openid-connect#validatinganidtoken

### 5. Integrity in information security

**The CIA triad, with one everyday example of each:**

| | Meaning | Everyday example |
|---|---|---|
| Confidentiality | Only the right people can read the information. | My bank statement can only be seen after I log in to my own account. |
| Integrity | Information is correct and has not been changed without permission. | Nobody can change a bank transfer from 10 OMR to 1000 OMR on the way. |
| Availability | The information or system is there when it is needed. | The ATM works at night when I need cash. |

**What does integrity mean? Which part of a JWT protects it?**

Integrity means I can trust the data is exactly what its creator made: nothing added, removed or changed. In a JWT, the **signature** protects the integrity of both the header and the payload.

**Does a JWT signature protect confidentiality? Why not? What must never go in a JWT payload?**

No. A normal JWT is only **signed**, not **encrypted**. The payload is just Base64URL, so anyone who gets the token can read it. The signature stops people from **changing** the token, not from **reading** it. So a JWT payload must never hold secrets: passwords, API keys or client secrets, card or bank numbers, national ID numbers, or any sensitive personal data I would not want a stranger to see. (Hiding the content would need encryption, which is JWE and not part of this task.)

**An attacker changes `email` in the payload and sends the token. What happens when my app checks it, and why?**

My app (Spring Security) hashes the `header.payload` it received with SHA-256. Because the payload changed, the hash is completely different. The signature is still the one Google made for the **original** payload, so the RSA check with Google's public key fails. Spring Security rejects the token as `invalid_id_token`, so the login fails and the attacker is not signed in. (Any API that checks JWTs sent by clients would answer 401 Unauthorized in the same situation.) The attacker cannot make a new valid signature, because that needs Google's **private key**.

Sources:
- https://csrc.nist.gov/glossary/term/integrity
- https://csrc.nist.gov/glossary/term/confidentiality
- https://www.techtarget.com/whatis/definition/Confidentiality-integrity-and-availability-CIA
- https://datatracker.ietf.org/doc/html/rfc7519#section-12

---

## Part 2: Hands-on with my own ID token

### Exercise A: Decode my token

How I copied my ID token:
I ran EmpAPI locally, signed in with Google at `http://localhost:8080/oauth2/authorization/google`, then opened a temporary endpoint `/me/id-token` that returns `OidcUser.getIdToken().getTokenValue()`, and copied the value into jwt.io. I removed the endpoint again afterwards so it is not committed.

**Header**

| Field | Value | Meaning |
|---|---|---|
| `alg` | `RS256` | The signature was made with RSA using SHA-256. |
| `kid` | `9e7b714e8bfb4ef03bac2570eb322bfb7d686ee9` | ID of the Google key that signed this token; I use it to find the matching public key in the JWKS. |
| `typ` | `JWT` | The token type is JWT. |

**Payload** (my real email, name and IDs replaced). Delete any row my token does not have, and add any it has that are missing.

| Claim | Value | Meaning |
|---|---|---|
| `iss` | `https://accounts.google.com` | Issuer: Google created and signed the token. |
| `azp` | `<my client id>` | Authorized party: the OAuth client the token was issued to (EmpAPI). |
| `aud` | `<my client id>` | Audience: the token is meant for my app; any other app must reject it. |
| `sub` | `<redacted>` | Google's unique, permanent ID for my account. This (not the email) is the right ID to store for a user. |
| `email` | `<redacted>@gmail.com` | My email address, included because I asked for the `email` scope. |
| `email_verified` | `true` | Google has confirmed I own this email address. |
| `at_hash` | `<redacted>` | Access token hash: part of a hash of the access token issued at the same time, so the app can check the two tokens belong together. |
| `nonce` | `<redacted>` | Random value Spring Security sent when login started; it must come back unchanged, which stops an old token being replayed. |
| `name` | `<redacted>` | My full name (from the `profile` scope). |
| `picture` | `<redacted>` | Link to my Google profile photo. |
| `given_name` | `<redacted>` | My first name. |
| `family_name` | `<redacted>` | My last name. |
| `iat` | `1797700949` | Issued at: when Google created the token (Unix seconds). |
| `exp` | `1797704549` | Expires at: after this the token must be rejected (Unix seconds). |

(`gmail.readonly` does not add a claim to the ID token. It only controls what the **access token** can do.)

**Token lifetime**

| | Unix time | Date and time (Asia/Muscat) |
|---|---|---|
| `iat` | `1797700949` | 19 Dec 2026, 21:22:29 (UTC+4) |
| `exp` | `1797704549` | 19 Dec 2026, 22:22:29 (UTC+4) |

The token is valid for: `exp - iat` = 1797704549 - 1797700949 = **3600 seconds = exactly 1 hour**

### Exercise B: Check the signature

Google's JWKS: https://www.googleapis.com/oauth2/v3/certs

How I found the matching key:
I opened the JWKS URL. It has a `keys` array with more than one key, because Google rotates its keys. I compared the `kid` of each key with the `kid` in my token's header and copied the whole `{ ... }` object of the one that matched. I pasted it into the public key box in jwt.io, and jwt.io showed **Signature Verified**.

Result: jwt.io showed **Signature Verified** with Google's public key. (Screenshot taken but not committed, because it comes from my real token.)

**Why do I only need Google's public key, and never its private key?**

Checking a signature only needs the key that **verifies**, which is the public key. The private key is only for **creating** signatures. If my app needed the private key, Google would have to hand its signing secret to every app, and then anyone could forge tokens. Keeping signing (private key) apart from checking (public key) is the whole point of RS256.

### Exercise C: Break the integrity on purpose

What I changed: one character in the encoded payload part of the token (the middle part, between the two dots). This changes the decoded payload while the signature stays the same.

Result: jwt.io showed **Invalid Signature** / "signature verification failed". (Screenshot taken but not committed, because it comes from my real token.)

**Why it failed** (using hash, signature, private key, public key and integrity):

Changing one letter of the payload gives a completely different SHA-256 **hash** of `header.payload`, so it no longer matches the hash that Google locked into the **signature**. A matching signature for the new payload would need Google's **private key**, which only Google has, so the check with Google's **public key** fails. That failure is how the signature protects the token's **integrity**: any change, even one character, is caught.

### Exercise D: SHA-256 for myself

Command I used (Git Bash; `-n` so no newline is added):

```
echo -n "Red Stack" | sha256sum
echo -n "red Stack" | sha256sum
```

| Input | SHA-256 |
|---|---|
| `Red Stack` | `f7331cf8c90ed4e3b50500bf64974033c06472a3cd4b2d02faefb7bf5170d31d` |
| `red Stack` | `add307b75fa9b6e82cfcdc2d817d56f0a09b458c93e3cd8dfab4c46b2b29c9a5` |

**How many characters are the same? What does this tell me about hashes and integrity?**

Comparing position by position, only **6 of the 64** characters match (positions 4, 15, 34, 46, 49 and 50). That is about what random chance gives (64 / 16 = 4 on average), even though the only difference in the inputs is a capital `R`. Hashing with plain `echo`, which adds a newline at the end, gives different hashes again; one invisible character changes everything.

Because any change at all gives a completely different hash, comparing hashes is a quick and reliable way to know whether data is **exactly** the same. That is why a JWT signs the hash of the header and payload: if anything changes, the hash changes and the signature no longer fits.

---

## Questions I still have

- How often does Google rotate its signing keys, and how does Spring Security know when to download the new JWKS?
- What is the exact difference between the ID token and the access token, and when should my API check one or the other?
- If a token is stolen before it expires, can it be cancelled, or do we just wait for `exp`?
