package io.github.pgatzka.helios.taurus.domain.service;

import io.github.pgatzka.helios.taurus.domain.core.DataWriteService;
import io.github.pgatzka.helios.taurus.domain.dro.InfoSourceDRO;
import io.github.pgatzka.helios.taurus.domain.dwo.InfoSourceDWO;
import org.jooq.DSLContext;
import org.jooq.generated.tables.records.InfoSourceRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.jooq.generated.tables.InfoSourceTable.INFO_SOURCE;

@Service
@Transactional
public class InfoSourceService extends DataWriteService<InfoSourceRecord, InfoSourceDRO, InfoSourceDWO> {

    public InfoSourceService(DSLContext dsl) {
        super(dsl, INFO_SOURCE);
    }

    @Override
    public InfoSourceDRO map(InfoSourceRecord record) {
        return record.into(InfoSourceDRO.class);
    }

    @Override
    protected void writeInsert(InfoSourceDWO entry, InfoSourceRecord record) {
        record.setName(entry.name());
        record.setEnabled(entry.enabled());
        record.setJobExecutionId(entry.jobExecutionId());
    }

    @Override
    protected void writeUpdate(InfoSourceDWO entry, InfoSourceRecord record) {
        record.setEnabled(entry.enabled());
        record.setJobExecutionId(entry.jobExecutionId());
    }

    public boolean existsByName(String name) {
        return exists(INFO_SOURCE.NAME.eq(name));
    }

    public Optional<InfoSourceDRO> findByName(String name) {
        return find(INFO_SOURCE.NAME.eq(name));
    }

    public InfoSourceDRO getByName(String name) {
        return findByName(name).orElseThrow(() -> new RuntimeException("record with name " + name + " does not exist in table '" + table.getName() + "'"));
    }

}
