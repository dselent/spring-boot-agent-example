BEGIN;

-- The first two generated IDs are used by the secure Postman test accounts.
INSERT INTO shop_user (name, email)
VALUES ('Postman Owner', 'postman-owner@example.com');

INSERT INTO shop_user (name, email)
VALUES ('Postman Other', 'postman-other@example.com');

COMMIT;
