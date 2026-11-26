INSERT INTO tenant (id, name)
VALUES (1, 'Studentų klubas'),
       (2, 'Žygeivių draugija');

INSERT INTO trip (id, tenant_id, name)
VALUES (1, 1, 'Savaitgalis Rygoje'),
       (2, 2, 'Žygis Kuršių nerijoje');

INSERT INTO member (id, tenant_id, trip_id, name)
VALUES (1, 1, 1, 'Ugnius'),
       (2, 1, 1, 'Saulius'),
       (3, 1, 1, 'Karolis'),
       (4, 2, 2, 'Ona'),
       (5, 2, 2, 'Petras');

INSERT INTO expense (id, tenant_id, trip_id, payer_id, amount_cents, description)
VALUES (1, 1, 1, 1, 20000, 'Apgyvendinimas'),
       (2, 1, 1, 2, 10000, 'Kuras'),
       (3, 2, 2, 4, 5000, 'Maistas');

INSERT INTO expense_share (expense_id, member_id, share_cents)
VALUES (1, 1, NULL),
       (1, 2, NULL),
       (1, 3, NULL),
       (2, 1, NULL),
       (2, 2, NULL),
       (2, 3, NULL),
       (3, 4, NULL),
       (3, 5, NULL);

SELECT setval(pg_get_serial_sequence('tenant', 'id'), (SELECT max(id) FROM tenant));
SELECT setval(pg_get_serial_sequence('trip', 'id'), (SELECT max(id) FROM trip));
SELECT setval(pg_get_serial_sequence('member', 'id'), (SELECT max(id) FROM member));
SELECT setval(pg_get_serial_sequence('expense', 'id'), (SELECT max(id) FROM expense));
