# NOTES - #933 JWT, Digital Signatures and Integrity

Author: Mohammed Alsiyabi
Token used: the Google ID token from my #930 app (EmpAPI, `openid profile email gmail.readonly`)

> No real token is stored anywhere in this folder. Personal details are replaced or blurred.

---

## Part 1: Reading

### 1. JWT structure

**What are the three parts of a JWT, and what is in each one?**


**What is Base64URL encoding, and why is it not a way to hide data?**


**What is a claim? Five registered claims and what each means:**

| Claim | Meaning |
|---|---|
| `iss` | |
| `sub` | |
| `aud` | |
| `exp` | |
| `iat` | |

**What does `alg` in the header mean? What does `kid` mean?**


Sources:
- 

### 2. Hashing and SHA-256

**What is a hash function? What does SHA-256 produce (how long is the output)?**


**Why is a hash one way? Why is it not the same as encryption?**


**What does "a tiny change in the input gives a completely different hash" mean?**


Sources:
- 

### 3. RSA and public/private keys

**What is asymmetric cryptography? How is it different from symmetric?**


**When signing with RSA, what is the private key used for and what is the public key used for?**


**Why can Google publish its public keys and it is still safe?**


Sources:
- 

### 4. Digital signatures

**What is a digital signature? Steps: hash the data, sign the hash with the private key, the receiver checks it with the public key.**


**What does `RS256` mean?**


**`HS256` vs `RS256`: which one does Google use for ID tokens, and why does that make sense?**


Diagram (Google signs with the private key, my app checks with the public key):

```
(draw it here)
```

Sources:
- 

### 5. Integrity in information security

**The CIA triad, with one everyday example of each:**

| | Meaning | Everyday example |
|---|---|---|
| Confidentiality | | |
| Integrity | | |
| Availability | | |

**What does integrity mean? Which part of a JWT protects it?**


**Does a JWT signature protect confidentiality? Why not? What must never go in a JWT payload?**


**An attacker changes `email` in the payload and sends the token. What happens when my app checks it, and why?**


Sources:
- 

---

## Part 2: Hands-on with my own ID token

### Exercise A: Decode my token

How I copied my ID token:


**Header**

| Field | Value | Meaning |
|---|---|---|
| `alg` | | |
| `kid` | `<key id>` | |
| `typ` | | |

**Payload** (my real email, name and IDs replaced)

| Claim | Value | Meaning |
|---|---|---|
| | | |

**Token lifetime**

| | Unix time | Date and time (Asia/Muscat) |
|---|---|---|
| `iat` | | |
| `exp` | | |

The token is valid for:

### Exercise B: Check the signature

Google's JWKS: https://www.googleapis.com/oauth2/v3/certs

How I found the matching key:


![Signature verified](screenshots/933-b-signature-verified.png)

**Why do I only need Google's public key, and never its private key?**


### Exercise C: Break the integrity on purpose

What I changed:

![Signature failed](screenshots/933-c-signature-failed.png)

**Why it failed** (using hash, signature, private key, public key and integrity):


### Exercise D: SHA-256 for myself

Command I used:

```
```

| Input | SHA-256 |
|---|---|
| `Red Stack` | |
| `red Stack` | |

**How many characters are the same? What does this tell me about hashes and integrity?**


---

## Questions I still have

