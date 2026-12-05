package io.github.pgatzka.helios.taurus.domain.service;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteService;
import io.github.pgatzka.helios.taurus.domain.dro.TableInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.TableInfoDWO;
import org.jooq.DSLContext;
import org.jooq.generated.tables.records.TableInfoRecord;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static org.jooq.generated.tables.TableInfoTable.TABLE_INFO;

@Service
public class TableInfoService extends DataWriteService<TableInfoRecord, TableInfoDRO, TableInfoDWO> {

    public TableInfoService(DSLContext dsl) {
        super(dsl, TABLE_INFO);
    }

    @Override
    public TableInfoDRO map(TableInfoRecord record) {
        return record.into(TableInfoDRO.class);
    }

    @Override
    protected void writeInsert(TableInfoDWO entry, TableInfoRecord record) {
        record.setSchemaInfoId(entry.schemaInfoId());
        record.setName(entry.name());
    }

    @Override
    protected void writeUpdate(TableInfoDWO entry, TableInfoRecord record) {
        // nothing to update
    }

    public Optional<TableInfoDRO> findBySchemaIdAndName(long schemaId, String name) {
        return find(TABLE_INFO.SCHEMA_INFO_ID.eq(schemaId), TABLE_INFO.NAME.eq(name));
    }

    public TableInfoDRO getBySchemaIdAndName(long schemaId, String name) {
        return find(TABLE_INFO.SCHEMA_INFO_ID.eq(schemaId), TABLE_INFO.NAME.eq(name)).orElseThrow(() -> new RuntimeException("table_info with schemaId " + schemaId + " and name '" + name + "' does not exist"));
    }

}
