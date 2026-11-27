CREATE TABLE IF NOT EXISTS users(id bigserial PRIMARY KEY,name text NOT NULL,email text UNIQUE NOT NULL,password_hash text NOT NULL,role text NOT NULL CHECK(role IN ('USER','ADMIN')));
CREATE TABLE IF NOT EXISTS tickets(id bigserial PRIMARY KEY,owner_id bigint NOT NULL REFERENCES users,title text NOT NULL,description text NOT NULL,category text NOT NULL,priority text NOT NULL,status text NOT NULL DEFAULT 'OPEN',deleted boolean NOT NULL DEFAULT false,created_at timestamptz DEFAULT now(),updated_at timestamptz DEFAULT now(),resolved_at timestamptz);
CREATE TABLE IF NOT EXISTS comments(id bigserial PRIMARY KEY,ticket_id bigint NOT NULL REFERENCES tickets,author_id bigint NOT NULL REFERENCES users,body text NOT NULL,created_at timestamptz DEFAULT now());
CREATE TABLE IF NOT EXISTS ticket_activity(id bigserial PRIMARY KEY,ticket_id bigint NOT NULL REFERENCES tickets,actor_id bigint NOT NULL REFERENCES users,event_type text NOT NULL,detail text NOT NULL,created_at timestamptz DEFAULT now());
CREATE INDEX IF NOT EXISTS tickets_owner ON tickets(owner_id,created_at);
CREATE INDEX IF NOT EXISTS tickets_queue ON tickets(status,priority);
CREATE INDEX IF NOT EXISTS comments_ticket ON comments(ticket_id,id);
CREATE INDEX IF NOT EXISTS activity_ticket ON ticket_activity(ticket_id,id);