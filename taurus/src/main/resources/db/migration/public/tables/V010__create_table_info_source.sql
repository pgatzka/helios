CREATE TABLE public.info_source
(
    id         BIGINT                   NOT NULL GENERATED ALWAYS AS IDENTITY,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    key        UUID                     NOT NULL DEFAULT uuidv7(),
    name       VARCHAR(50)              NOT NULL,
    enabled    BOOLEAN                  NOT NULL,
    CONSTRAINT pk_info_source__id PRIMARY KEY (id),
    CONSTRAINT uk_info_source__key UNIQUE (key),
    CONSTRAINT uk_info_source__name UNIQUE (name)
);
