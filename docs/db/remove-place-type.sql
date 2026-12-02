-- Run once on the previous MySQL schema before deploying the updated application.
ALTER TABLE place
    ADD CONSTRAINT uk_place_school_floor_name UNIQUE (school_id, floor, name),
    DROP INDEX uk_place_school_type_floor_name,
    DROP COLUMN type;
