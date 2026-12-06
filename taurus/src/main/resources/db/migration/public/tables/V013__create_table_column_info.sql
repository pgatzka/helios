CREATE TABLE public.column_info
(
    id               BIGINT                   NOT NULL GENERATED ALWAYS AS IDENTITY,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    key              UUID                     NOT NULL DEFAULT uuidv7(),
    table_info_id    BIGINT                   NOT NULL,
    name             VARCHAR(255)             NOT NULL,
    type             VARCHAR(255)             NOT NULL,
    nullable         BOOLEAN                  NOT NULL,
    length           INT,
    precision        INT,
    job_execution_id BIGINT                   NOT NULL,
    CONSTRAINT pk_column_info PRIMARY KEY (id),
    CONSTRAINT uk_column_info__key UNIQUE (key),
    CONSTRAINT uk_column_info__table_info_id__name UNIQUE (table_info_id, name),
    CONSTRAINT fk_column_info__table_info_id FOREIGN KEY (table_info_id) REFERENCES public.table_info (id),
    CONSTRAINT fk_column_info__job_execution_id FOREIGN KEY (job_execution_id) REFERENCES batch.batch_job_execution (job_execution_id)
);
