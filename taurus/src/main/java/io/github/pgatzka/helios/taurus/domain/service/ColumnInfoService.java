package io.github.pgatzka.helios.taurus.domain.service;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteService;
import io.github.pgatzka.helios.taurus.domain.dro.ColumnInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.ColumnInfoDWO;
import org.jooq.DSLContext;
import org.jooq.generated.tables.records.ColumnInfoRecord;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.jooq.generated.tables.ColumnInfoTable.COLUMN_INFO;

@Service
public class ColumnInfoService extends DataWriteService<ColumnInfoRecord, ColumnInfoDRO, ColumnInfoDWO> {

    public ColumnInfoService(DSLContext dsl) {
        super(dsl, COLUMN_INFO);
    }

    @Override
    public ColumnInfoDRO map(ColumnInfoRecord record) {
        return record.into(ColumnInfoDRO.class);
    }

    @Override
    protected void writeInsert(ColumnInfoDWO entry, ColumnInfoRecord record) {
        record.setName(entry.name());
        record.setTableInfoId(entry.tableInfoId());
        record.setType(entry.type());
        record.setNullable(entry.nullable());
        record.setLength(entry.length());
        record.setPrecision(entry.precision());
        record.setJobExecutionId(entry.jobExecutionId());
    }

    @Override
    protected void writeUpdate(ColumnInfoDWO entry, ColumnInfoRecord record) {
        record.setType(entry.type());
        record.setNullable(entry.nullable());
        record.setLength(entry.length());
        record.setPrecision(entry.precision());
        record.setJobExecutionId(entry.jobExecutionId());
    }

    public Optional<ColumnInfoDRO> findByTableInfoIdAndName(long tableInfoId, String name){
        return find(COLUMN_INFO.TABLE_INFO_ID.eq(tableInfoId), COLUMN_INFO.NAME.eq(name));
    }

    public List<ColumnInfoDRO> findAllByTableInfoIds(Collection<Long> tableInfoIds){
        return findAll(COLUMN_INFO.TABLE_INFO_ID.in(tableInfoIds));
    }

}
