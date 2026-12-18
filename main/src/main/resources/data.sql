INSERT INTO users (username, password, email, nickname, status, create_time, update_time)
VALUES ('admin', 'Admin@123', 'admin@test.com', '管理员', 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE username = username;
