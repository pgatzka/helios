package io.github.pgatzka.helios.taurus.domain.service;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteService;
import io.github.pgatzka.helios.taurus.domain.dro.SchemaInfoDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.SchemaInfoDWO;
import org.jooq.DSLContext;
import org.jooq.generated.tables.records.SchemaInfoRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.jooq.generated.tables.SchemaInfoTable.SCHEMA_INFO;

@Service
@Transactional
public class SchemaInfoService extends DataWriteService<SchemaInfoRecord, SchemaInfoDRO, SchemaInfoDWO> {

    public SchemaInfoService(DSLContext dsl) {
        super(dsl, SCHEMA_INFO);
    }

    @Override
    public SchemaInfoDRO map(SchemaInfoRecord record) {
        return record.into(SchemaInfoDRO.class);
    }

    @Override
    protected void writeInsert(SchemaInfoDWO entry, SchemaInfoRecord record) {
        record.setInfoSourceId(entry.infoSourceId());
        record.setName(entry.name());
    }

    @Override
    protected void writeUpdate(SchemaInfoDWO entry, SchemaInfoRecord record) {
        // nothing to update
    }

    public Optional<SchemaInfoDRO> findByInfoSourceIdAndName(long infoSourceId, String name) {
        return find(SCHEMA_INFO.INFO_SOURCE_ID.eq(infoSourceId), SCHEMA_INFO.NAME.eq(name));
    }
    public SchemaInfoDRO getByInfoSourceIdAndName(long infoSourceId, String name) {
        return get(SCHEMA_INFO.INFO_SOURCE_ID.eq(infoSourceId), SCHEMA_INFO.NAME.eq(name));
    }

}
