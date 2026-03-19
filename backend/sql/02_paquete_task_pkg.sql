CREATE OR REPLACE PACKAGE TASK_PKG AS

    FUNCTION GET_ALL_TASKS RETURN SYS_REFCURSOR;

    FUNCTION GET_TASK_BY_ID(p_task_id IN NUMBER) RETURN SYS_REFCURSOR;

    PROCEDURE CREATE_TASK(
        p_title       IN  VARCHAR2,
        p_description IN  VARCHAR2,
        p_task_id     OUT NUMBER
    );

    PROCEDURE UPDATE_TASK(
        p_task_id     IN NUMBER,
        p_title       IN VARCHAR2,
        p_description IN VARCHAR2,
        p_completed   IN NUMBER
    );

    PROCEDURE DELETE_TASK(p_task_id IN NUMBER);

END TASK_PKG;
/

CREATE OR REPLACE PACKAGE BODY TASK_PKG AS

    FUNCTION GET_ALL_TASKS RETURN SYS_REFCURSOR IS
        v_cursor SYS_REFCURSOR;
    BEGIN
        OPEN v_cursor FOR
            SELECT TASK_ID, TITLE, DESCRIPTION, COMPLETED, CREATED_AT, UPDATED_AT
            FROM TASKS
            ORDER BY CREATED_AT DESC;
        RETURN v_cursor;
    END GET_ALL_TASKS;

    FUNCTION GET_TASK_BY_ID(p_task_id IN NUMBER) RETURN SYS_REFCURSOR IS
        v_cursor SYS_REFCURSOR;
    BEGIN
        OPEN v_cursor FOR
            SELECT TASK_ID, TITLE, DESCRIPTION, COMPLETED, CREATED_AT, UPDATED_AT
            FROM TASKS
            WHERE TASK_ID = p_task_id;
        RETURN v_cursor;
    END GET_TASK_BY_ID;

    PROCEDURE CREATE_TASK(
        p_title       IN  VARCHAR2,
        p_description IN  VARCHAR2,
        p_task_id     OUT NUMBER
    ) IS
    BEGIN
        INSERT INTO TASKS (TITLE, DESCRIPTION)
        VALUES (p_title, p_description)
        RETURNING TASK_ID INTO p_task_id;
        COMMIT;
    END CREATE_TASK;

    PROCEDURE UPDATE_TASK(
        p_task_id     IN NUMBER,
        p_title       IN VARCHAR2,
        p_description IN VARCHAR2,
        p_completed   IN NUMBER
    ) IS
    BEGIN
        UPDATE TASKS
        SET TITLE       = p_title,
            DESCRIPTION = p_description,
            COMPLETED   = p_completed
        WHERE TASK_ID = p_task_id;
        COMMIT;
    END UPDATE_TASK;

    PROCEDURE DELETE_TASK(p_task_id IN NUMBER) IS
    BEGIN
        DELETE FROM TASKS WHERE TASK_ID = p_task_id;
        COMMIT;
    END DELETE_TASK;

END TASK_PKG;
/
