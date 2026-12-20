# Crypto Lab — Notes

**Ticket:** #941 — public/private key encryption, AES-256 and Base64 by hand, then in Java
**Author:** Isam Ali
**Partner (Part 1):** `<TODO: partner's name>`
**Online tool used:** CyberChef — https://gchq.github.io/CyberChef/

> ⚠️ **Safety:** All keys here are **fresh practice keys** generated for this task. My **private key is never committed** (`keys/private.pem` is in `.gitignore`). I never pasted any real password, token, client secret or work key into an online tool.

This builds on the JWT reading (#933) and Google sign-in (#930/#932): there I *read* about RSA and signatures; here I *do* it.

---

## Part 1: Online tools (in pairs)

### Exercise A: Make your key pair

I generated a fresh 2048-bit RSA key pair in PEM. My **public key** is committed at [`keys/public.pem`](keys/public.pem) (not pasted inline here).

**Key questions:**
- The **public key** starts with `-----BEGIN PUBLIC KEY-----` and the **private key** starts with `-----BEGIN PRIVATE KEY-----`. (If a tool gives the old PKCS#1 form, the private one reads `-----BEGIN RSA PRIVATE KEY-----`.)
- The **private key is much longer** than the public key. A public key is essentially just the modulus `n` and the public exponent `e` (usually 65537). The private key contains `n` plus the private exponent `d` **and** the secret primes `p`, `q` and the precomputed CRT values used to speed up decryption — far more data, so many more lines of PEM.

> **TODO (pairs):** confirm I sent my partner only the **public** key (Slack DM) and **never** the private key.

### Exercise B: Send each other secret messages

Flow: **You → partner:** I encrypt with my **partner's public key** (CyberChef *RSA Encrypt* → *To Base64*) and send the Base64. My partner decrypts with **their own private key** (*From Base64* → *RSA Decrypt*). Then we swap directions.

| Step | Value |
|---|---|
| My message to partner (plain) | `<TODO: e.g. Meet at 10 in Lab 2>` |
| Encrypted with **partner's public key**, Base64 | `<TODO: ~344-char Base64>` |
| Partner decrypts with **their private key** | `<TODO: should read back the same sentence>` |
| Partner's message to me (plain) | `<TODO>` |
| Encrypted with **my public key**, Base64 | `<TODO>` |
| I decrypt with **my private key** | `<TODO>` |

**Decrypting with the wrong private key:** if I try to decrypt a message meant for my partner (encrypted with *their* public key) using **my** private key, it **fails** (padding/decrypt error). Only the private key that is the mathematical pair of the public key used to encrypt can undo it — my key is from a different pair, so the RSA math produces garbage that fails the PKCS#1 padding check.

### Exercise C: Both directions with my own keys (alone)

1. **Public → private:** encrypt with my **public key**, decrypt with my **private key** → **works** (this is confidentiality: only I can read it).
2. **Private → public:** lock with my **private key**, unlock with my **public key** → **works**. In CyberChef this is literally called **RSA Sign** / **RSA Verify** — which is exactly what a JWT signature is: lock a value with the private key so that anyone with the public key can confirm it came from me.
3. **Attacker:** encrypt with my **public key**, then try to decrypt with the **same public key** → **fails**.

**Attacker screenshot:** [`screenshots/exercise-c-attacker-error.png`](screenshots/exercise-c-attacker-error.png)

> **TODO:** capture the CyberChef error screenshot for step 3. (My Java program in Part 2 reproduces the same failure as `BadPaddingException` — see the run output below.)

**3–5 sentences linking step 3 to the "attacker changes the JWT" story:**
A JWT signature is the payload's SHA-256 hash locked with Google's **private** key, and that lock can only be opened with Google's **public** key. An attacker who edits the payload must produce a new matching signature, but they only have Google's *public* key, never the private one. If they try to "sign" the new hash by locking it with the **public** key (step 3), my app's verify step — which also uses the public key — cannot open it, so verification fails. This is exactly the step-3 error: a public key can only *undo* what the matching private key locked, never what the public key itself locked. So changing the token without the private key is detectable, and that is why the forgery is rejected.

### Exercise D: AES-256 (shared key)

Settings: **CBC** mode, **256-bit key** (64 hex chars), **16-byte IV** (32 hex chars), output **Base64**. Example values (I generated my own — generate fresh ones yourself):

| Field | Value (example) |
|---|---|
| Key (64 hex) | `42c7b28cc14bd3692b6d746aece4cd8d2b2ac7bf8e42d6de2371febabfc96f71` |
| IV (32 hex) | `aa4cbbf44366be5a72f7f8883da3eb29` |
| Plain text | `Meet at 10 in Lab 2` |
| Encrypted (Base64) | `4//JVL1U8WoEUSeqDRzmqBOcWnOupSv7gmP2z6qf+sg=` |

1. **Encrypt** with AES Encrypt (key + IV above) → the Base64 above.
2. **Decrypt** with AES Decrypt and the **same** key and IV → `Meet at 10 in Lab 2` (works).
3. **Change one character of the key** and decrypt again → it **fails** with a *bad decrypt* / padding error (I verified this with `openssl`: flipping one hex digit of the key gives `bad decrypt`). AES-256 keys have no built-in error correction, so even a one-character change is a completely different key and cannot recover the data.

**Both AES questions:**
- **How is AES different from RSA?** AES is **symmetric**: one **shared secret key** both encrypts and decrypts, it is very fast, and it has no public/private split. RSA is **asymmetric**: a public/private **key pair**, slower, and limited in how much data it can encrypt at once. In practice systems combine them: AES encrypts the actual data, and RSA is used only for small things like exchanging the AES key or signing a hash.
- **Why can't Google publish its AES key like it publishes a public key?** Because an AES key is a **shared secret** that does **both** jobs — whoever has it can not only read messages but also *create* valid ones. Publishing it would let anyone forge. A public key is safe to publish precisely because it can only *verify/encrypt*, never *sign/decrypt*; the secret half stays private. There is no "public" half of an AES key to share.

### Exercise E: UTF-8 and Base64

| Input | UTF-8 bytes (hex) | Base64 |
|---|---|---|
| `Red Stack` | `52 65 64 20 53 74 61 63 6b` | `UmVkIFN0YWNr` |
| `سلام` | `d8 b3 d9 84 d8 a7 d9 85` | `2LPZhNin2YU=` |
| `Isam Ali` | `49 73 61 6d 20 41 6c 69` | `SXNhbSBBbGk=` |

**Decode** `QXNzYWxhbSBPIEFsYWlrdW0=` → **`Assalam O Alaikum`**

**Answers:**
- **`سلام` is 8 bytes in UTF-8, not 4.** It has 4 characters, but Arabic letters live outside the ASCII range (U+0600+), and UTF-8 encodes each of those code points as **2 bytes**. So 4 characters × 2 bytes = 8 bytes. UTF-8 uses 1 byte only for ASCII; other scripts use 2–4 bytes per character.
- **Is Base64 a safe way to hide a password? No.** Base64 is just an **encoding** — a reversible mapping of bytes to safe characters with **no key and no secret**. Anyone can run *From Base64* and get the original back instantly (as I did with `QXNz...` above). It provides zero confidentiality. Hiding data needs **encryption** (a key), not encoding.

---

## The two checks my app makes on a JWT signature (in my own words)

When my app receives a Google ID token (`header.payload.signature`), it proves the token is genuine and unchanged with **two** steps:

1. **Check 1 — unlock the signature with Google's public key.** The signature is a hash that Google locked with its **private** key. My app uses Google's **public** key (from the JWKS, picked by `kid`) to unlock it. If this fails, the token was **not** signed by Google, so reject it. Unlocking gives me *the hash Google computed over the original `header.payload`.*
2. **Check 2 — recompute the hash and compare.** My app takes the `header.payload` it actually received and computes its **SHA-256 hash** itself. It compares that to the hash from Check 1. If the two hashes are **equal**, the header and payload are byte-for-byte what Google signed → accept. If they differ, something changed in transit → reject.

Both must pass: Check 1 proves *who signed it* (authenticity), Check 2 proves *it wasn't changed afterward* (integrity). An attacker who edits the payload breaks Check 2, and cannot fix it because making a new valid signature needs Google's private key, which they don't have.

---

## Part 2: Java implementation

Maven project in [`crypto-lab/`](.), built with Java's built-in `java.security` / `javax.crypto` (no external crypto dependency). Cipher: `RSA/ECB/PKCS1Padding`, text ↔ bytes via **UTF-8**, bytes ↔ text via **Base64**.

**Keys are read from `.pem` files** (`keys/private.pem`, `keys/public.pem`), never hard-coded. The private key is git-ignored; if the files are missing the program generates a pair once so it still runs after a clone.

**The six required methods** (in [`Main.java`](src/main/java/org/example/cryptolab/Main.java)):
`loadPrivateKey`, `loadPublicKey`, `encryptWithPrivateKey`, `decryptWithPublicKey`, `encryptWithPublicKey`, `decryptWithPrivateKey` — all called from `main`. The attacker case (public → public) is caught so the program never crashes.

### Build and run

```bash
cd experiments_area/from_isam_ali/crypto-lab
mvn clean compile
java -cp target/classes org.example.cryptolab.Main
# or: mvn -q exec:java
```

### Actual output

```
== Private key -> Public key ==
Original  : Assalam O Alaikum Red Stack
Encrypted : tdsAN/dLqIefJkgTYVjeujWGkqxxYV9biv3oANpIyOjQcTLClHizTrhf8wUzxK8t... (344 chars)
Decrypted : Assalam O Alaikum Red Stack
Match     : true

== Public key -> Private key ==
Original  : Assalam O Alaikum Red Stack
Encrypted : a75rOeLbM4/F6B55WTOfrMf60ek2PJ7Ml4tAzHPCe3PlTKqLRNMqeuf7egligX6X... (344 chars)
Decrypted : Assalam O Alaikum Red Stack
Match     : true

== Attacker: Public key -> Public key ==
Decryption failed: BadPaddingException
```

(The Base64 above is trimmed here for readability; the program prints the full ~344-char text. It is different on every run — that's expected with PKCS#1 padding.)

**What the attacker case proves:** encrypting with the public key and then trying to decrypt with the *same* public key throws `javax.crypto.BadPaddingException` — caught and printed, no crash. A public key cannot undo what a public key locked; only the matching private key can. This is the same reason a tampered JWT fails verification.

---

## Questions I still have

- RSA/PKCS#1 can only encrypt ~245 bytes with a 2048-bit key. I understand that's why real systems use **hybrid** crypto (RSA to move an AES key, AES for the bulk data) — I'd like to build a small hybrid example next.
- CyberChef calls the private→public direction *RSA Sign / RSA Verify*, while my Java code just uses `Cipher` in encrypt/decrypt mode. I'd like to confirm how this differs from the "proper" `java.security.Signature` API (which hashes first), since the ticket said not to use `Signature` here.
