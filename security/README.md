# Spring Security Codehunt - Multiple Roles Support

This project demonstrates a Spring Boot application with Spring Security, supporting multiple roles per user.

## Features
- User registration with multiple roles
- Secure login
- Transaction API

## Branch Naming
If you are working on the feature for multiple roles, use a branch name like:
```
feature/multiple-user-roles
```

## Registration API Documentation

### Endpoint
```
POST /public/api/signup
```

### Request Body
Send a JSON object with the following fields:

| Field     | Type     | Description                  |
|-----------|----------|------------------------------|
| emailId   | String   | User's email (unique)        |
| password  | String   | User's password              |
| name      | String   | User's name                  |
| number    | String   | User's phone number          |
| roles     | String[] | Array of roles (e.g. ["ROLE_USER", "ROLE_ADMIN"]) |

#### Example
```json
{
  "emailId": "user@example.com",
  "password": "password123",
  "name": "User Name",
  "number": "1234567890",
  "roles": ["ROLE_USER", "ROLE_ADMIN"]
}
```

### Response
- **200 OK**: Returns the created user object (without password).
- **400 Bad Request**: If required fields are missing or invalid.

### Notes
- The `roles` field must be an array of strings. At least one role should be provided.
- Passwords are stored securely using BCrypt.

---

For more details, see the code in `SignUpRequest.java`, `UserDetailsImpl.java`, and `MyController.java`.
