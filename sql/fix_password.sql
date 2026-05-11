USE seat_selection;
UPDATE user SET password='$2a$10$.kz3nqEQ//zDvTaJgtk8rOQClPVBNzNeKwSsavqfdTxIh9l7Dgy9i' WHERE id=1;
UPDATE user SET password='$2a$10$a9WapmaIPVDo7SSrWw.dTu7XVBs8eJbo4ve2cPzd1RjLUnrEjce/i' WHERE id=2;
UPDATE user SET password='$2a$10$a9WapmaIPVDo7SSrWw.dTu7XVBs8eJbo4ve2cPzd1RjLUnrEjce/i' WHERE id=3;
SELECT id, username, LEFT(password,35) AS pwd_start FROM user;
