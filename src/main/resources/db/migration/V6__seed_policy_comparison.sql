INSERT INTO trip (tenant_id, name)
VALUES (1, 'Savaitgalis Taline'),
       (2, 'Savaitgalis Taline');

INSERT INTO member (tenant_id, trip_id, name)
SELECT t.tenant_id, t.id, n.name
FROM trip t
         CROSS JOIN (VALUES (1, 'Ugnius'), (2, 'Saulius'), (3, 'Karolis')) AS n (position, name)
WHERE t.name = 'Savaitgalis Taline'
ORDER BY t.id, n.position;

INSERT INTO expense (tenant_id, trip_id, payer_id, amount_cents, description)
SELECT m.tenant_id, m.trip_id, m.id, 10000, 'Vakarienė'
FROM member m
         JOIN trip t ON t.id = m.trip_id
WHERE t.name = 'Savaitgalis Taline'
  AND m.name = 'Saulius';

INSERT INTO expense_share (expense_id, member_id, share_cents)
SELECT e.id, m.id, NULL
FROM expense e
         JOIN trip t ON t.id = e.trip_id
         JOIN member m ON m.trip_id = t.id
WHERE t.name = 'Savaitgalis Taline';
