USE flowsuite_db;

INSERT INTO plans (
    name,
    price,
    max_seats,
    max_projects,
    api_limit,
    advanced_analytics
)
VALUES
    ('FREE', 0, 3, 2, 1000, FALSE),
    ('STARTER', 499, 10, 20, 10000, FALSE),
    ('PROFESSIONAL', 999, 50, -1, 100000, TRUE)
ON DUPLICATE KEY UPDATE
    price = VALUES(price),
    max_seats = VALUES(max_seats),
    max_projects = VALUES(max_projects),
    api_limit = VALUES(api_limit),
    advanced_analytics = VALUES(advanced_analytics);
