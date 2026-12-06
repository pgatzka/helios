package io.github.pgatzka.helios.taurus.domain.core;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jooq.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class DataReadService<R extends TableRecord<R>, DRO extends DataReadObject> implements RecordMapper<R, DRO> {

    protected final DSLContext dsl;

    protected final Table<R> table;

    protected final Field<Long> idField;

    public DRO getById(long id) {
        return findById(id).orElseThrow(() -> new RuntimeException("record with id " + id + " does not exist in table '" + table.getName() + "'"));
    }

    public Optional<DRO> findById(long id) {
        return dsl.fetchOptional(table, idField.eq(id)).map(this);
    }

    public List<DRO> findAll() {
        return dsl.fetch(table).map(this);
    }

    public List<DRO> findAll(Condition... conditions){
        return dsl.fetch(table, conditions).map(this);
    }

    // CHECK AND REFACTOR

    protected List<R> findAllRecords() {
        return dsl.fetch(table);
    }

    public Optional<DRO> find(Condition... conditions) {
        return findRecord(conditions).map(this);
    }

    protected Optional<R> findRecord(Condition... conditions) {
        return dsl.fetchOptional(table, conditions);
    }

    protected Optional<R> findRecordById(long id) {
        return findRecord(idField.eq(id));
    }

    protected R getRecordById(long id) {
        return findRecordById(id).orElseThrow(() -> new RuntimeException("record with id " + id + " does not exist in table '" + table.getName() + "'"));
    }

    public DRO get(Condition... conditions) {
        return find(conditions).orElseThrow(() -> new RuntimeException("no record found"));
    }

    public boolean exists(Condition... conditions) {
        return dsl.fetchExists(table, conditions);
    }

}
