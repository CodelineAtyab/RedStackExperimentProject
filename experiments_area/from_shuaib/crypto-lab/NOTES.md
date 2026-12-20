# Crypto Lab Notes (#941)

- **Name:** Shuaib
- **Partner:** Omar
- **Tool used:** [CyberChef](https://gchq.github.io/CyberChef/)
- **Settings:** RSA 2048 bits, PEM keys, one short English sentence per message

---

## Exercise A: My key pair

My public key (same as `keys/public.pem`):

```
-----BEGIN PUBLIC KEY-----
MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAnnR0/aiLu8Ys7HLkeGyH
LfLuDjBh1dNwKmZFgOO8EwQwdvzINLBNoSN9x+WuRz3rUcXNkeUHAp8SrvfWjvhL
YCQjxm4d7dOsItny8NZBEJW+UKFqdtXsGUdW1LHB3K3J+5iJwgvBT8q+PsNsjttd
80QGQboWYLEBtZVePtOrywF5bBsNYrryeLVjzEceOt9O9PuuV7XJYl9OYIsShi9o
P9c/trcJrI4nVPUFJbvjyB1kBGJIkrQdJdxpCkyTo0HN01XRzyLQk41XLQ5+l6c0
CvRZCJH6a39H2Pb1WArxYHAmDTizuA5kpOwcW1jkJac5FS0k3XC+p+NH8hu1uF3c
3QIDAQAB
-----END PUBLIC KEY-----
```

**What do the first lines look like?**
- Public key: `-----BEGIN PUBLIC KEY-----` ... `-----END PUBLIC KEY-----`
- Private key: `-----BEGIN PRIVATE KEY-----` (CyberChef may show `-----BEGIN RSA PRIVATE KEY-----`, which is the older PKCS#1 format)

**Which one is longer?** The private key, by far (about 1,700 characters vs about 450 for the public key). The public key only holds the modulus `n` and the public exponent `e` (usually 65537). The private key holds `n`, `e`, the private exponent `d`, the two primes `p` and `q`, and some extra numbers that make decryption faster.

---

## Exercise B: Secret messages with Omar

> ⚠️ SAMPLE DATA: replace with the real messages from the exchange with Omar before submitting.

| Direction | Plain text | Base64 (encrypted) |
|---|---|---|
| Me → Omar (with Omar's public key) | `Meet at 10 in Lab 2` | `FzGkF0w7NgwTOAQ78IJCAS5v1RHx9+V7miz2Jxov4+gXbA4lplDJS0EdOCF3yW2t8W1j8gUXL6aWB1i/LznxAp5e1nWjoGFju0A+j15reS0uwd9ktvTynHL7lXbqSaNdYldJjHQ2Ffg4o8GTU2r1fBA8XS6fa6TPTlRXTT5XxDOOVpuARtcWaX+znhDiUqI46PRdBXLIp5w8v8PAQ4w2RaSztRMFpajetADEQFY4yY76Taid+9987P6igpAUrTKnFzl/ySrONIcZuXVW3tfTruzJxaXIRgPY7j9rbNnUxFGM4cm9CL4NP+HNxd1xt4KCPU+uprZ7euNHB+v76DH6bA==` |
| Omar → me (with my public key) | `See you at the lab, Shuaib` | `WvXErW+Z8l6e/UTfvAVdrSTbX/hs/Jk5z78gAR2S/nB7xnv5wtzBzzH/pwbacrM2P8MQMa5X/JYVmBd+IBUu6n2SAeV+UrRwdJ+3R3WuXyWVB/nONQlrORZxV2d6Hb8uaD9JtYnxElqiPz/fRYQmqb5tp5k0s1OL1v5nRH2FGhzYj/ZvvCq/G1rjWmzbF5sjcO319oQ4aiOJFOnwJIz8WTQv7Zb5t0DMt5TmKx6t9U4aw/YZOTS4u4fHSmQXaYEFqgZjOdmOAftV/NM15izxP35njvFuWEMYdqoZBKlz1Igh6V0dOupqseVb+AP4NAQlHN3o9PYh0RuxAcvEhVMGow==` |

**Decrypting Omar's message to someone else with my private key:** it fails with a decryption / padding error. That message was locked with the *other person's* public key, so only *their* private key can unlock it. My private key belongs to a different key pair, so the maths does not give back the original bytes, and the padding check fails.

---

## Exercise C: Both directions with my own keys

1. Public key → private key: **works**. Original text comes back.
2. Private key → public key (CyberChef **RSA Sign / RSA Verify**): **works**. Verify says the signature is valid.
3. Public key → public key (attacker): **fails**.

![Attacker error](screenshots/attacker-error.png)

CyberChef recipe: **RSA Encrypt** (my public key) → **RSA Decrypt** with the same public key pasted into the private key box. Output:
`Error: Could not convert private key from PEM; PEM header type is not "ENCRYPTED PRIVATE KEY", "PRIVATE KEY", or "RSA PRIVATE KEY".`
CyberChef will not even try: a public key is simply not able to do the private key's job.

**Link to the JWT story:**
An attacker who changes a JWT payload has to make a new signature for the new `header.payload`. A real signature has to be made with Google's private key, and the attacker only has Google's public key, because that is the only one Google publishes. Step 3 shows what happens if they lock the new hash with the public key instead: when my app tries to unlock it with the same public key, it fails, just like CyberChef failed. So the fake token is rejected at Check 1, and the attacker cannot get past it without stealing Google's private key.

---

## Exercise D: AES-256

- Mode: CBC, key = 64 hex characters (256 bits), IV = 32 hex characters (16 bytes), output Base64
- Key used (practice key only): `41c5ab2d6487f0a6aaae99d948a2923c34fd7aced6c24e70cf868514d723e4ca`
- IV used: `4ac8859188cb74269cefe73be9755700`
- Plain text: `Meet at 10 in Lab 2`
- Encrypted (Base64): `31TAKCuE9EDXDCHTIC9DVosyvFL5TlolhwY5YBqVkOs=`
- Encrypt → decrypt with same key and IV: **works**, output is `Meet at 10 in Lab 2`
- Changed one character of the key (first `4` → `5`, so the key starts `51c5ab...`): **fails**. CyberChef shows `Unable to decrypt input with these parameters.` The wrong key gives garbage bytes, the padding check at the end fails, and nothing comes back.

**How is AES different from RSA?**
AES is symmetric: the **same** key locks and unlocks. RSA is asymmetric: a key pair, and what one key locks only the other can unlock. AES is much faster and can encrypt large data. RSA is slow and can only encrypt a small amount (245 bytes for 2048-bit RSA with PKCS1 padding).

**Why can't Google publish an AES key like it publishes its public keys?**
With AES, the key that checks is the same key that creates. If Google put its AES key online, anyone could use it to make a valid signature for any fake token. With RSA, the published public key can only *check* signatures; making one needs the private key, which stays with Google.

---

## Exercise E: UTF-8 and Base64

| Input | UTF-8 bytes (hex) | Base64 |
|---|---|---|
| `Red Stack` | `52 65 64 20 53 74 61 63 6b` | `UmVkIFN0YWNr` |
| `سلام` | `d8 b3 d9 84 d8 a7 d9 85` | `2LPZhNin2YU=` |
| `Shuaib` | `53 68 75 61 69 62` | `U2h1YWli` |

**Decoded:** `QXNzYWxhbSBPIEFsYWlrdW0=` → `Assalam O Alaikum`

**How many bytes is `سلام`, and why more than 4?**
8 bytes. It has 4 letters, but UTF-8 uses 1 byte only for ASCII characters (English letters, digits). Arabic letters are in the range U+0600–U+06FF, and UTF-8 needs **2 bytes** for each of them. 4 letters × 2 bytes = 8 bytes.

**Is Base64 a safe way to hide a password?**
No. Base64 is **encoding**, not encryption. There is no key. Anyone can paste it into CyberChef (or run `Base64.getDecoder()`) and get the password back in one second. It only turns bytes into safe text characters so they can travel in JSON, URLs or PEM files.

---

## The two checks of a JWT signature (in my own words)

A Google ID token has three parts: `header.payload.signature`. Google made the signature by taking the SHA-256 hash of `header.payload` and locking it with Google's private key.

1. **Check 1: Did Google sign it?** My app takes the signature and tries to unlock it with Google's **public key** (found by the `kid` in the header). If unlocking fails, this signature was not made with Google's private key, so I reject the token.
2. **Check 2: Was it changed?** If Check 1 works, I now have the hash that Google computed when it signed. I compute the SHA-256 hash myself from the header and payload I actually received. If my hash and Google's hash are the same, nothing was changed. If even one character of the payload was changed (for example the email), the hashes are completely different, and I reject the token.

An attacker can pass neither check: changing the payload breaks Check 2, and making a new signature to fix it needs Google's private key, which breaks Check 1.

---

## Part 2: Java

Project: `crypto-lab/` (Maven, no dependencies, only `java.security` and `javax.crypto`).

**Run it:**

```bash
# generate practice keys (Git Bash). genpkey writes PKCS#8, which Java reads directly
mkdir -p keys
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out keys/private.pem
openssl pkey -in keys/private.pem -pubout -out keys/public.pem

mvn compile
mvn exec:java
```

**Output from my run:**

```
== Private key -> Public key ==
Original  : Assalam O Alaikum Red Stack
Encrypted : Lnj/5+Majj9ZBVPaafy99afbjklYa3tKLz8NeTWw/LmJYx4O24jjDFZXINpbwG5KJWY681h4kTmyAWkfK5wUQ5XMaU76QRET40kH+0O+cXwevVVUtGgI+1D5SIQprGd5rsrMeJLuA9/kofKhdlEH18+Haj9f8Yu78eQMT9/UrbW/2T9QtvWCd3VG9ss15w0Bm6zLtDn+hDXqc6I3hDj3eeKxg0fsTyNSJgVd6KoYPIglZF68B9nGEImo+9GZOjy+VVFpJlyAvutwrvzBqs4DeRx+UgtejW2FIh4FJS0mgo/oAUafAPZGRvE4oIZT1uKkP+PJMfFzKV5YWHXnFg+Sig== (344 chars)
Decrypted : Assalam O Alaikum Red Stack
Match     : true

== Public key -> Private key ==
Original  : Assalam O Alaikum Red Stack
Encrypted : GUzxoiyAXt/r1KvPmQH8T/BAxy5EVqFMeREnwyXPeNCKQcVGS9jU4i9IpmBlwCzXPLRePuTZXCzgCXPpLSjAX8kOn5eVkK4WBifLhGVNLISAH3QlsM2Yimc/UYy8/qxCRcY8munJhbaHEAu8WzQKwUA21GlqKrj7j0IbFy/gVnS9mKYftp4+PHDzXgtYbiNNq5a6XIpvzOm62TY/PKICFRdZHZ/r74mYRi2lRjEs9LMH3wsAu+kbOk2DCYQI5jJL21jevV4mHz34tPbYUrAkmlpdalxGc3/0ZTlElqmCMYsbEQrzeUUvo6p9rvw7FcOppS/1MXPeA17FNogVIzuUIw== (344 chars)
Decrypted : Assalam O Alaikum Red Stack
Match     : true

== Attacker: Public key -> Public key ==
Decryption failed: BadPaddingException
```

Things I learned while building it:
- `PKCS8EncodedKeySpec` is for `-----BEGIN PRIVATE KEY-----`, `X509EncodedKeySpec` is for `-----BEGIN PUBLIC KEY-----`. A PKCS#1 key (`BEGIN RSA PRIVATE KEY`) gives an `InvalidKeySpecException`.
- Reading a PEM in Java is: remove the BEGIN/END lines and the newlines, then Base64-decode. That is the DER bytes of the key.
- Encrypting with the private key in Java uses `Cipher.ENCRYPT_MODE` with the private key. Java's `Cipher` then uses the signature-style padding, so the public key can unlock it.
- The attacker case throws `BadPaddingException`: the public-key operation runs, but the bytes that come out do not have the padding Java expects, so it refuses to return anything.
- The encrypted text is always 344 Base64 characters: 2048 bits = 256 bytes, and 256 bytes in Base64 = 344 characters (with `==` at the end).
- The Base64 output changes on every run with the public key because PKCS1 padding adds random bytes. With the private key it is the same every time.

---

## Questions I still have

- None
