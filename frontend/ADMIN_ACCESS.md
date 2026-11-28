# Admin access

The **Manage rooms** item appears only when the signed-in JWT contains `role: "ADMIN"`.
This frontend check is for navigation only. The room service independently verifies the
signed JWT and enforces admin-only POST, PUT, and DELETE requests.

See the backend `ADMIN_SETUP.md` for promoting an account in the `starlight_auth` database.
After promotion, sign out and sign in again to receive a JWT with the updated role.
