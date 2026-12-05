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

    protected @Nullable Integer getInteger(@NonNull String column, @NonNull ResultSet resultSet) throws SQLException {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }

    protected @Nullable Boolean getBoolean(@NonNull String column, @NonNull ResultSet resultSet) throws SQLException {
        boolean value = resultSet.getBoolean(column);
        return resultSet.wasNull() ? null : value;
    }

}
