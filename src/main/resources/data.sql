INSERT INTO equipment (name, type)
SELECT name, type FROM (VALUES
    ('Проектор', 'AV'),
    ('Интерактивная доска', 'AV'),
    ('Веб-камера', 'AV'),
    ('Система видеоконференций', 'AV'),
    ('Маркерная доска', 'Офис'),
    ('Флипчарт', 'Офис'),
    ('Телевизор 65"', 'AV'),
    ('Кофемашина', 'Кухня'),
    ('Кулер с водой', 'Кухня'),
    ('Принтер', 'Офис')
) AS t(name, type)
WHERE NOT EXISTS (SELECT 1 FROM equipment LIMIT 1);
