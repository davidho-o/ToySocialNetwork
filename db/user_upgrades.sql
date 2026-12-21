-- login
ALTER TABLE users ADD COLUMN username VARCHAR(50);
ALTER TABLE users ADD COLUMN password VARCHAR(64);

-- existing users are given the username = first_name+id, password "1234"
UPDATE users
SET username = lower(first_name) || id,
    password = encode(sha256('1234'::bytea), 'hex');

ALTER TABLE users ALTER COLUMN username SET NOT NULL;
ALTER TABLE users ALTER COLUMN password SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT users_username_unique UNIQUE (username);

-- messages
CREATE TABLE messages (
                          id       BIGSERIAL PRIMARY KEY,
                          from_id  BIGINT    NOT NULL REFERENCES users(id) ON DELETE CASCADE,
                          text     TEXT      NOT NULL,
                          date     TIMESTAMP NOT NULL DEFAULT now(),
                          reply_to BIGINT    REFERENCES messages(id) ON DELETE SET NULL
);

CREATE TABLE message_recipients (
                                    message_id BIGINT NOT NULL REFERENCES messages(id) ON DELETE CASCADE,
                                    to_id      BIGINT NOT NULL REFERENCES users(id)    ON DELETE CASCADE,
                                    PRIMARY KEY (message_id, to_id)
);