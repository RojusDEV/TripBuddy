DELETE FROM expense WHERE id = 2;

UPDATE expense
SET amount_cents = 30000,
    description  = 'Pramogos'
WHERE id = 1;
