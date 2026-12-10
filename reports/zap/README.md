# ZAP Security Scan Archive

## Scan Information

- Scan date: 2026-12-10
- Tool: OWASP ZAP 2.17.0
- Target: http://localhost:8080
- Report format: HTML

## Risk Summary

| Risk Level | Count |
|---|---:|
| High | 0 |
| Medium | 0 |
| Low | 0 |
| Informational | 2 |
| Total | 2 |

## Informational Findings

The report contains two informational finding details:

1. Session Management Response Identified
2. Authentication Request Identified

These are informational identification results, not confirmed security vulnerabilities.

## Report Files

- `2026-12-10-ZAP-Report-redacted.html`: Sanitized report intended for version control.
- `2026-12-10-ZAP-Report-original.html`: Original report containing test credentials or tokens. Keep local and do not commit or publish.

## Sanitization

The redacted report was checked for the following patterns:

- Test account usernames
- JWT token patterns
- Unredacted password values
- Cookie and Set-Cookie headers
- Bearer tokens

The specified checks returned zero matches. This does not constitute a guarantee that all possible sensitive information has been removed.

## Report Limitations

The Alert Counts table contains inconsistent category counts: the two displayed categories add up to three, while the reported total is two.

The detailed report contains one entry for each of the two informational finding types. The original report has not been altered to conceal this inconsistency.

The report does not establish the total number of scan requests or prove that no HTTP 500 responses occurred. Those results must be documented separately if independently verified.
