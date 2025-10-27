CREATE SEQUENCE IF NOT EXISTS public.notes_seq
	INCREMENT BY 50
	MINVALUE 1
	MAXVALUE 9223372036854775807
	START 1
	CACHE 1
	NO CYCLE;
	
CREATE TABLE IF NOT EXISTS public.users (
	id int4 NOT NULL,
	"password" varchar(255) NOT NULL,
	username varchar(255) NOT NULL,
	CONSTRAINT users_pkey PRIMARY KEY (id)
);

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

CREATE SEQUENCE IF NOT EXISTS public.users_seq
	INCREMENT BY 50
	MINVALUE 1
	MAXVALUE 9223372036854775807
	START 1
	CACHE 1
	NO CYCLE;