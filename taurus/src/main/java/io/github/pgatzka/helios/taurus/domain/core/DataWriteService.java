package io.github.pgatzka.helios.taurus.domain.core;

import org.jooq.DSLContext;
import org.jooq.Table;
import org.jooq.TableField;
import org.jooq.UpdatableRecord;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Transactional
public abstract class DataWriteService<R extends UpdatableRecord<R>, DRO extends DataReadObject, DWO extends DataWriteObject> extends DataReadService<R, DRO> {

    protected DataWriteService(DSLContext dsl, Table<R> table, TableField<R, Long> idField) {
        super(dsl, table, idField);
    }

    protected DataWriteService(DSLContext dsl, Table<R> table) {
        super(dsl, table, table.field("id", Long.class));
    }

    public void upsert(DWO entry) {
        R recordToStore = entry.id() == null ? insert(entry) : update(entry);
        recordToStore.store();
    }

    public void upsertAll(List<? extends DWO> entries) {
        List<R> recordsToStore = entries.stream().map(entry -> entry.id() == null ? insert(entry) : update(entry)).toList();
        dsl.batchStore(recordsToStore).execute();
    }

    private R insert(DWO entry) {
        R record = dsl.newRecord(table);
        writeInsert(entry, record);
        return record;
    }

    protected abstract void writeInsert(DWO entry, R record);

    private R update(DWO entry) {
        R record = getRecordById(Objects.requireNonNull(entry.id(), "'id' must not be null"));
        writeUpdate(entry, record);
        return record;
    }

    protected abstract void writeUpdate(DWO entry, R record);

    public int deleteByIds(Collection<Long> ids){
        return dsl.deleteFrom(table).where(idField.in(ids)).execute();
    }

}
