package io.github.pgatzka.helios.taurus.batch.validator;

import io.github.pgatzka.helios.taurus.DataSourceRegistry;
import io.github.pgatzka.helios.taurus.domain.service.InfoSourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.parameters.InvalidJobParametersException;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersValidator;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
@RequiredArgsConstructor
public class LoadJobValidator implements JobParametersValidator {

    private final DataSourceRegistry dataSourceRegistry;

    private final InfoSourceService infoSourceService;

    @Override
    public void validate(JobParameters parameters) throws InvalidJobParametersException {
        String infoSourceName = parameters.getString("infoSourceName");
        if (infoSourceName == null) {
            throw new InvalidJobParametersException("Missing parameter 'infoSourceName'");
        }

        if (!infoSourceService.existsByName(infoSourceName)) {
            throw new InvalidJobParametersException("Info source with name '" + infoSourceName + "' does not exist");
        }

        try {
            Objects.requireNonNull(dataSourceRegistry.get(infoSourceName));
        } catch (Exception e) {
            throw new IllegalStateException("Could not obtain data source for info source '" + infoSourceName + "'", e);
        }

        String type = parameters.getString("type");
        if (type == null) {
            throw new InvalidJobParametersException("Missing parameter 'type'");
        }

        Long infoSourceId = parameters.getLong("infoSourceId");
        if (infoSourceId == null) {
            throw new InvalidJobParametersException("Missing parameter 'infoSourceId'");
        }
    }

}
