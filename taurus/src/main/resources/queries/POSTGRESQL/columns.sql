SELECT columns.table_schema                                                   AS schema_name,
       columns.table_name                                                     AS table_name,
       columns.column_name                                                    AS name,
       columns.data_type                                                      AS type,
       CASE columns.is_nullable WHEN 'YES' THEN TRUE WHEN 'NO' THEN FALSE END AS nullable,
       columns.numeric_precision                                              AS precision,
       columns.character_maximum_length                                       AS length
FROM information_schema.columns columns
join information_schema.tables tables on tables.table_schema = columns.table_schema and tables.table_name = columns.table_name
where tables.table_type = 'BASE TABLE'
ORDER BY columns.table_schema,
         columns.table_name,
         columns.column_name;