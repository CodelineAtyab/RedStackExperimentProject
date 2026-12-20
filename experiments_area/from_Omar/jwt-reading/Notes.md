# #933 – JWT Reading: What is inside a Google ID token?

Branch: `feature/933-om4rk1ng-jwt-reading`

---

## Part 1: Reading

### 1. JWT structure

Sources: https://jwt.io/introduction, https://datatracker.ietf.org/doc/html/rfc7519

**The three parts of a JWT**

A JWT looks like `xxxxx.yyyyy.zzzzz`, three parts separated by dots:

| Part | What is in it |
|---|---|
| **Header** | How the token was signed: the algorithm (`alg`), the key ID (`kid`) and the type (`typ`). |
| **Payload** | The **claims**: facts about the user and the token (who issued it, who it is for, who the user is, when it expires). |
| **Signature** | The result of signing `header.payload` with the issuer's key. It proves the first two parts were not changed. |

**Base64URL**

Base64URL turns bytes into text using only letters, numbers, `-` and `_`, so the token can safely go in a URL or HTTP header. It is like normal Base64 but replaces `+` with `-` and `/` with `_`, and drops the `=` padding.
It is **encoding, not encryption**: there is no key. Anyone can decode it back, for example by pasting it in jwt.io, so it hides nothing.

**Claims**

A claim is one piece of information in the payload, written as a name/value pair, like `"email": "user@example.com"`.

| Registered claim | Meaning |
|---|---|
| `iss` (issuer) | Who created and signed the token. For Google: `https://accounts.google.com` |
| `sub` (subject) | The unique, never-changing ID of the user at the issuer |
| `aud` (audience) | Who the token is for: my app's client ID. My app must reject tokens meant for other apps. |
| `exp` (expiration time) | After this time the token must not be accepted (seconds since 1 Jan 1970 UTC) |
| `iat` (issued at) | When the token was created |
| `nbf` (not before) | The token is not valid before this time |
| `jti` (JWT ID) | A unique ID for this token, used to stop it being reused |

**`alg` and `kid`**

- `alg`: the algorithm used to create the signature, for example `RS256`. The receiver uses it to know how to check the signature.
- `kid` (key ID): which key was used to sign. Google has several keys and changes them over time (key rotation), so the `kid` tells you which public key from Google's key list to use for checking.

---

### 2. Hashing and SHA-256

Sources: https://en.wikipedia.org/wiki/SHA-2, https://en.wikipedia.org/wiki/Cryptographic_hash_function

**What is a hash function?**
A function that takes any input (one letter or a whole file) and gives back a fixed-size "fingerprint". The same input always gives the same hash.
**SHA-256** always produces **256 bits = 32 bytes**, usually shown as **64 hex characters**.

**Why is it one way? Why is it not encryption?**
- A hash throws information away: infinite possible inputs map to a fixed 256-bit output. There is no way to calculate the input back from the hash, only to guess inputs and compare.
- **Encryption** is two way: with the right key you can decrypt and get the original data back. A hash has **no key and no "un-hash"**.
- So encryption is for **keeping data secret**, and hashing is for **checking data was not changed**.

**"A tiny change gives a completely different hash"**
This is called the **avalanche effect**. Changing even one bit of the input changes about half the bits of the output, so you cannot tell from two hashes how similar the inputs were. (See Exercise D.)

---

### 3. RSA and public/private keys

Sources: https://en.wikipedia.org/wiki/Public-key_cryptography, https://en.wikipedia.org/wiki/RSA_(cryptosystem)

**Symmetric vs asymmetric**

| | Symmetric | Asymmetric |
|---|---|---|
| Keys | **One** shared secret key | A **pair**: private key + public key |
| Who has the key | Both sides must have the same secret | Private key: only the owner. Public key: anyone. |
| Problem | You must share the secret safely, and anyone with it can also create/sign | Nobody needs the private key except the owner |
| Example | AES, HMAC (`HS256`) | RSA (`RS256`), ECDSA |

**RSA when signing**
- **Private key** (kept secret by Google): used to **create** the signature.
- **Public key** (published): used to **check** the signature.

**Why can Google publish its public keys safely?**
The public key can only **verify** signatures, it cannot **create** them. It is mathematically infeasible to work out the private key from the public key (that would mean factoring a huge number). So anyone can check Google's tokens, but only Google can make them.

---

### 4. Digital signatures

Sources: https://en.wikipedia.org/wiki/Digital_signature, https://datatracker.ietf.org/doc/html/rfc7518#section-3.3

**What is a digital signature?**
A value attached to data that proves **who** created it (authenticity) and that it **was not changed** (integrity).

**Steps:**
1. **Sender (Google):** hash the data (`header.payload`) with SHA-256.
2. **Sender:** sign that hash with its **private key**. The result is the signature.
3. **Receiver (my app):** hash the same `header.payload` itself.
4. **Receiver:** use Google's **public key** to check that the signature matches this hash.
5. If they match, the data is exactly what Google signed. If not, reject it.

**What does `RS256` mean?**
**RS**A signature + SHA-**256** hash: the data is hashed with SHA-256 and that hash is signed with an RSA private key.

**`HS256` vs `RS256`**

| | HS256 | RS256 |
|---|---|---|
| Type | HMAC with SHA-256, **symmetric** | RSA with SHA-256, **asymmetric** |
| Key | One shared secret, used both to sign and to check | Private key to sign, public key to check |
| Who can check | Only someone who has the secret, and they can also forge tokens | Anyone with the public key, and they **cannot** forge tokens |

**Google uses `RS256`.** That makes sense because **millions of apps** must check Google's ID tokens. With HS256 Google would have to give every app the secret, and then any app could create fake tokens. With RS256 Google publishes only the public key, so everyone can check but nobody else can sign.

---

### 5. Integrity in information security

Sources: https://en.wikipedia.org/wiki/Information_security#Key_concepts, https://www.nist.gov/cybersecurity

**The CIA triad**

| | Meaning | Everyday example |
|---|---|---|
| **Confidentiality** | Only the right people can **read** the data | My bank PIN is known only to me |
| **Integrity** | The data is **not changed** without anyone noticing | The amount on a bank transfer cannot be changed on the way |
| **Availability** | The data/system is **there when needed** | I can use the ATM at any time |

**Integrity and JWT**
Integrity means the data is complete and correct and has not been modified by anyone unauthorised. In a JWT, the **signature** protects integrity: it covers both the header and the payload.

**Does the signature protect confidentiality?**
**No.** The header and payload are only Base64URL **encoded**, not encrypted, so anyone who gets the token can read them. The signature only says "this was not changed", not "this is secret".
So you must **never** put secrets in a JWT payload: passwords, API keys, card numbers, or sensitive personal data.

**An attacker changes `"email"` to someone else's email**
The payload changes, so when my app hashes `header.payload` it gets a **different hash**. The signature was made by Google for the **old** hash, so checking it with Google's public key **fails**, and the app rejects the token. The attacker cannot make a new valid signature because they don't have Google's **private key**.

---

## Part 2: Hands-on with my own ID token

### Why my real token is not in these notes

The token I used is a **Google OpenID Connect ID token**: a **JWT** (`header.payload.signature`) signed by Google with **RS256**.

I deliberately did **not** copy the token, or any of its real values, into these notes, for security reasons:

- **It is a real credential.** While it is valid, anyone who has it can present it as proof of who I am to an app that trusts it.
- **It is only encoded, not encrypted.** Anyone can paste it into jwt.io and read my name, email, Google user ID and my app's client ID. That is exactly the confidentiality point from topic 5.
- **Git keeps everything forever.** Even if I deleted it later, it would stay in the repo history and in the PR, where everyone with access to the repo can see it.
- **The issue says so:** no real token in the repo or the PR, and personal details blurred.

So below I only describe the **structure** of the token, the meaning of each field, and its lifetime. Personal values are replaced with placeholders.

How I got the token: I added a temporary `GET /token` endpoint to my #930 app that returns `OidcUser.getIdToken().getTokenValue()`, signed in with Google, and pasted the result into jwt.io. That endpoint was **not** committed.

### Exercise A: Decoded token

**Header**

```json
{
  "alg": "RS256",
  "kid": "<Google key ID>",
  "typ": "JWT"
}
```

| Field | Meaning |
|---|---|
| `alg` | `RS256`: signed with RSA + SHA-256 |
| `kid` | Which of Google's public keys signed this token. I used it to find the matching key in Google's JWKS. |
| `typ` | The token type: a JWT |

**Payload** (shape only, values replaced)

```json
{
  "iss": "https://accounts.google.com",
  "azp": "<my client id>",
  "aud": "<my client id>",
  "sub": "<my Google user id>",
  "email": "<my email>",
  "email_verified": true,
  "at_hash": "<hash of the access token>",
  "nonce": "<random value from the login request>",
  "name": "<my full name>",
  "picture": "<my profile picture URL>",
  "given_name": "<first name>",
  "family_name": "<last name>",
  "iat": "<issued-at time>",
  "exp": "<expiry time>"
}
```

| Claim | Meaning |
|---|---|
| `iss` | Issuer: Google created and signed this token |
| `azp` | Authorized party: the client ID of the app that asked for the token (my app) |
| `aud` | Audience: who the token is for (my app's client ID). My app must check this is its own ID. In my token `azp` and `aud` are the same. |
| `sub` | My unique Google user ID. It never changes, even if I change my email. |
| `email` | My email address |
| `email_verified` | `true` means Google has confirmed I own this email |
| `at_hash` | A hash of the access token, which links the ID token to the access token issued with it |
| `nonce` | A random value my app (Spring) sent in the login request. Google puts it back so the app knows the token belongs to **this** login (prevents replay attacks). |
| `name` | My full name |
| `picture` | URL of my profile picture |
| `given_name` | First name |
| `family_name` | Last name |
| `iat` | Issued at: when Google created the token (seconds since 1 Jan 1970 UTC) |
| `exp` | Expiry: after this time the token is no longer valid |

**Times**

| Claim | Date (UTC) | Oman time (UTC+4) |
|---|---|---|
| `iat` | Thu 17 Dec 2026, 13:37:13 | 17:37:13 |
| `exp` | Thu 17 Dec 2026, 14:37:13 | 18:37:13 |

Token lifetime: `exp − iat = 3600` seconds = **1 hour**.

### Exercise B: Signature verified

1. Google's public keys (JWKS): https://www.googleapis.com/oauth2/v3/certs
2. I took the `kid` from my token's header, found the key with the same `kid` in the JWKS, and pasted that key into jwt.io as the public key.
3. Result: **Signature Verified**.

![Signature verified](screenshots/signature-verified.png)

**Why only the public key?**
Checking a signature only needs the **public** key: it confirms that the signature was made by the matching private key for exactly this header and payload. The private key is only needed to **create** signatures, and only Google has it. If apps needed the private key, they could forge tokens.

### Exercise C: Integrity broken on purpose

I changed one letter in the `name` claim in jwt.io.

![Signature invalid](screenshots/signature-invalid.png)

**Why it failed:**
Changing one letter of the payload gives a completely different **hash** of `header.payload`. The **signature** was made with Google's **private key** over the original hash, so when it is checked with Google's **public key** it no longer matches. This shows the **integrity** of the token is broken, so the token must be rejected.

### Exercise D: SHA-256

Command used (Git Bash, `printf` so no newline is added):

```bash
printf "Red Stack" | sha256sum
printf "red Stack" | sha256sum
```

| Input | SHA-256 |
|---|---|
| `Red Stack` | `f7331cf8c90ed4e3b50500bf64974033c06472a3cd4b2d02faefb7bf5170d31d` |
| `red Stack` | `add307b75fa9b6e82cfcdc2d817d56f0a09b458c93e3cd8dfab4c46b2b29c9a5` |

**How many characters are the same?**
Only **6 of 64** characters are the same in the same position, which is about what you'd expect by pure chance. The inputs differ in just one letter (`R` vs `r`), but the hashes look completely unrelated.

**What this tells me:**
Because the smallest change gives a totally different hash, you can't change data "a little" without it being noticed. Comparing hashes is a quick, reliable way to check **integrity**, and that is exactly what happens inside the JWT signature check.

---

## Diagram

```
          GOOGLE                                         MY APP
  header.payload                                  header.payload (received)
        |                                                 |
     SHA-256                                           SHA-256
        |                                                 |
      hash ---- sign with PRIVATE key ---> signature --> check with PUBLIC key
                                                          |
                                           match → valid   |   no match → reject
```

---

## Blockers

No blockers.

---

## Questions I still have

- How often does Google rotate its signing keys, and how long does an old `kid` stay in the JWKS?
- In my Spring Boot app, which class actually verifies the ID token signature during `.oauth2Login()`?
