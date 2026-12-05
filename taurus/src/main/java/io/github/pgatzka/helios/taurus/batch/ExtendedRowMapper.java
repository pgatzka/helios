package io.github.pgatzka.helios.taurus.batch;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class ExtendedRowMapper<R> implements RowMapper<R> {

    protected @Nullable String getString(@NonNull String column, @NonNull ResultSet resultSet) throws SQLException {
        String value = resultSet.getString(column);
        return value != null ? value.strip() : null;
    }

}
