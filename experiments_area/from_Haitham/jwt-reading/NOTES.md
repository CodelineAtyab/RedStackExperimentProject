# #933 - JWT reading

## Part 1 - Reading

### 1. JWT structure

A Google ID token is a signed JSON Web Token. The dots separate three parts in `header.payload.signature`.

- The header identifies the signing algorithm (`alg`) and the key used (`kid`).
- The payload contains claims. A claim is a named statement about the user or the token. Five registered claims are the issuer (`iss`), user identifier (`sub`), intended audience (`aud`), issue time (`iat`) and expiry time (`exp`).
- The signature lets the app check who signed the token and whether the signed data changed.

Base64URL represents bytes as text using URL-friendly characters such as `-` and `_`. Anyone with the token can reverse the encoding and read the header and payload without a key.

Sources: [JWT introduction](https://jwt.io/introduction), [RFC 7519 - Registered claims](https://www.rfc-editor.org/rfc/rfc7519#section-4.1), [RFC 7515 - Header parameters](https://www.rfc-editor.org/rfc/rfc7515#section-4.1)

### 2. Hashing and SHA-256

A hash function takes data of any length and produces a fixed-length result called a digest. SHA-256 produces 256 bits, which is 32 bytes or 64 hexadecimal characters.

Encryption has a key that lets the receiver recover the original data. SHA-256 has no decryption key. Finding an input that produces a given digest is designed to be computationally impractical. Changing just the capital R in Red Stack changed most of the digest in Exercise D.

Sources: [NIST - Cryptographic hash function](https://csrc.nist.gov/glossary/term/cryptographic_hash_function), [NIST - Secure Hash Standard](https://csrc.nist.gov/pubs/fips/180-4/upd1/final)

### 3. RSA and keys

Symmetric cryptography uses a shared secret. Asymmetric cryptography uses a pair of related keys. For RSA signatures, Google keeps its private key to sign tokens and publishes the public key so apps can verify them. Knowing the public key does not make it practical to recover the private key or create a valid signature for a changed token.

Source: [RFC 8017 - RSA signature schemes](https://www.rfc-editor.org/rfc/rfc8017#section-8)

### 4. Digital signatures

Google hashes the encoded header, the dot and the encoded payload together. It uses its private key to sign that digest using the RSA signature scheme. EmpAPI hashes the same data and uses Google's public key to check the signature.

- RS256 uses RSA with SHA-256. This is the algorithm shown in the Google token header below.
- HS256 uses HMAC with SHA-256. Anyone with the shared secret needed to verify a token could also create one.
- RS256 lets many apps verify Google's tokens while only Google holds the signing key.

Sources: [RFC 7518 - Algorithms](https://www.rfc-editor.org/rfc/rfc7518#section-3), [Google - ID token fields](https://developers.google.com/identity/gsi/web/reference/js-reference#credential)

### 5. Integrity and the CIA triad

| Principle | Meaning | Everyday example |
| --- | --- | --- |
| Confidentiality | Only authorized people can read the data. | A private email stays between the sender and recipient. |
| Integrity | Unauthorized changes are prevented or detected. | A bank detects a change to a signed payment amount. |
| Availability | People can use the service when they need it. | The banking app stays accessible during a server outage. |

If someone replaces the email address in a signed token, the original signature fails verification and the app should reject the token. The signature protects integrity. The payload is still readable, so passwords, client secrets and private keys must stay out of it.

Sources: [NIST - Information security objectives](https://csrc.nist.gov/pubs/fips/199/final), [RFC 7519 - Privacy considerations](https://www.rfc-editor.org/rfc/rfc7519#section-12)

## Part 2 - Practical exercises

### A. Decode the Google ID token

#### Header

| Field | Value | Meaning |
| --- | --- | --- |
| `alg` | RS256 | Algorithm Google used to sign the token. |
| `kid` | `9e7b714e8bfb4ef03bac2570eb322bfb7d686ee9` | Identifies the signing key in Google's public key set. |
| `typ` | JWT | Token type. |

![Decoded header showing RS256, the key ID and JWT](screenshots/Screenshot%203.png)

#### Payload

| Claim | Value | Meaning |
| --- | --- | --- |
| `iss` | `https://accounts.google.com` | Google issued the token. |
| `azp` | Hidden | Client ID of the application authorized to use the ID token. |
| `aud` | Hidden | Intended audience. EmpAPI checks that its client ID is included. |
| `sub` | Hidden | Google's unique identifier for the user. |
| `email` | Hidden | User's email address. |
| `email_verified` | true | Google verified the email address. |
| `at_hash` | Hidden | A partial hash of the access token used to check that it belongs with this ID token. |
| `nonce` | Hidden | Links the token to the original sign-in request and helps prevent replay. |
| `name` | Hidden | User's full name. |
| `picture` | Hidden | Link to the user's profile picture. |
| `given_name` | Hidden | User's given name. |
| `iat` | 1797491452 | Issued on 17 December 2026 at 11:10:52 AM in Muscat (UTC+4). |
| `exp` | 1797495052 | Expired on 17 December 2026 at 12:10:52 PM in Muscat (UTC+4). |

The lifetime was `1797495052 - 1797491452 = 3600` seconds, or **60 minutes**.

Sources: [Google - OpenID Connect](https://developers.google.com/identity/openid-connect/openid-connect), [OpenID Connect Core - ID token](https://openid.net/specs/openid-connect-core-1_0.html#IDToken), [Access token hash](https://openid.net/specs/openid-connect-core-1_0.html#CodeIDToken)

### B. Verify the signature

The header's `kid` matched the second RSA key in [Google's public key set](https://www.googleapis.com/oauth2/v3/certs). The key was marked `use: sig` and `alg: RS256`. The [jwt.io debugger](https://jwt.io/) showed **Signature Verified**.

![Matching key ID highlighted in Google's JWKS](screenshots/Screenshot%202.png)

![Valid JWT and Signature Verified](screenshots/Screenshot%201.png)

Google's public key is enough to check the signature against the signed data. Only the signer needs the private key. EmpAPI also needs to check the issuer, audience and expiry before accepting a token.

### C. Change the payload

![Valid JWT and Invalid Signature after changing the payload](screenshots/Screenshot%204.png)

Changing one character in the payload changed the hash while the original signature stayed the same. Google's public key could no longer verify that signature, even though the JWT structure was still valid. This protects integrity because creating a valid signature for the changed data would require Google's private key.

### D. Compare SHA-256 hashes

Both inputs used UTF-8 with no trailing newline.

| Input | SHA-256 |
| --- | --- |
| `Red Stack` | `f7331cf8c90ed4e3b50500bf64974033c06472a3cd4b2d02faefb7bf5170d31d` |
| `red Stack` | `add307b75fa9b6e82cfcdc2d817d56f0a09b458c93e3cd8dfab4c46b2b29c9a5` |

Only **6 of 64** hexadecimal characters matched in the same position. The other 58 changed when R became r. Comparing a new hash with a trusted original hash makes even a small change easy to detect.

## Questions I still have

No Questions
