
## Server binding test

The configured port is `8081`, so the API is expected at `http://<host>:8081`.

| `server.address` | Result |
|---|---|
| `127.0.0.1` | `http://127.0.0.1:8081` works locally. `localhost` also works. | 
| `localhost` | `http://localhost:8081` works locally. A colleague cannot reach it. |
| `<private-ip>` | `http://<private-ip>:8081` works locally. `localhost` does not to work. A colleague on the same Wi-Fi may reach it if the firewall allows the connection. | 
| `0.0.0.0` | `localhost`, `127.0.0.1`, and the private IP all work. A colleague on the same Wi-Fi may reach `http://<private-ip>:8081/feedback` if the firewall and network allow it. |

`0.0.0.0` is the recommended final value when colleagues need network access.

### JPQL and generated SQL

JPQL refers to entity classes and Java fields; Hibernate translates it to SQL.

`GET /feedbacks/type/COMPLAIN` -- `FeedbackRepository.findByType`:

```jpql
SELECT feedback FROM Feedback feedback WHERE feedback.type = :type
```

SQL:
select f1_0.id,f1_0.customer_id,f1_0.feedback_message,f1_0.feedback_type
from feedback_records f1_0
where f1_0.feedback_type=?

## DDL and DML

DDL changes the database structure, such as creating or changing a table. DML
changes the rows stored in those tables, such as inserting a customer or
updating a feedback message.
