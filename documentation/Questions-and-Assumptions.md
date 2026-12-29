# Questions and assumptions

| Question for council | Development assumption |
|---|---|
| Which invoice formats are accepted? | PDF, JPG and PNG only. |
| Which currencies are supported? | Currency is stored as a short code; no conversion is performed. |
| Maximum file size? | 10 MB by default, configurable. |
| Approved AI provider? | OpenAI-compatible API is optional; mock mode is available for local tests. |
| Invoice retention period? | Files remain in the configured upload directory; retention policy is not automated. |
| Who can approve? | Demo build has a local clerk identity only. Production must add authentication and role authorization. |
| What happens to duplicates? | Flag as HIGH risk and block approval until a human resolves the case. |
| Tax rules? | Basic subtotal + tax = total check with configurable decimal tolerance. No jurisdiction-specific tax rules. |

Additional assumption: the application records a manual decision but never initiates payment.
