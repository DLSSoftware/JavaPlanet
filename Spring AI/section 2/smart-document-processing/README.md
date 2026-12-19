# Smart Document Processing Application (Spring AI ETL: load, chunk, extract metadata)

## Run
1. Start MySQL 8 locally (edit username/password in application.properties; the database is created automatically).
2. mvn spring-boot:run   (no API key is needed)

## Endpoints (Postman, base URL http://localhost:8080)
| Method | URL | Purpose |
|---|---|---|
| POST | /api/documents/upload?chunkSize=100 | form-data, key `file` (type File): PDF, DOCX, TXT, HTML |
| POST | /api/documents/text?chunkSize=60 | JSON body with plain text |
| GET | /api/documents | List processed documents |
| GET | /api/documents/{id} | One document with metadata |
| GET | /api/documents/{id}/chunks | Chunks with word count, keywords, metadata |
| DELETE | /api/documents/{id} | Delete document and its chunks |

## POST /api/documents/text?chunkSize=60
```json
{
  "fileName": "remote-work-policy.txt",
  "content": "Remote Work Policy. Employees may work remotely up to three days a week with manager approval. Remote employees must use the corporate VPN and enable multi-factor authentication for every login. Company laptops must be encrypted and updated every month. Confidential documents must never be stored on personal devices. Employees are expected to be available during core hours from ten in the morning to four in the afternoon. Team meetings are held on video and cameras should be on for discussions. Travel and internet expenses are reimbursed only when approved in advance by the department head. Violations of the security rules can lead to disciplinary action and withdrawal of remote work privileges."
}
```
