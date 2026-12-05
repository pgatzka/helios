SELECT tables.table_schema AS schema_name,
       tables.table_name   AS name,
       tables.table_type
FROM information_schema.tables tables
WHERE table_type = 'BASE TABLE'
ORDER BY tables.table_schema,
         tables.table_name;