CREATE TABLE IF NOT EXISTS public.notes (
	id int4 NOT NULL,
	created_at timestamp(6) NULL,
	deleted_at timestamp(6) NULL,
	updated_at timestamp(6) NULL,
	"content" varchar(255) NULL,
	title varchar(255) NULL,
	tags _varchar NULL,
	"version" int8 NULL,
	CONSTRAINT notes_pkey PRIMARY KEY (id)
);