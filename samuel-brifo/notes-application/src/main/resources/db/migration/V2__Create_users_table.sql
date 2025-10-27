CREATE TABLE IF NOT EXISTS public.users (
	id int4 NOT NULL,
	"password" varchar(255) NOT NULL,
	username varchar(255) NOT NULL,
	CONSTRAINT users_pkey PRIMARY KEY (id)
);