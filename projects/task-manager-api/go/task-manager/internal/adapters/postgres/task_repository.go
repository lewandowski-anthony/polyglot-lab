package postgres

import (
	"context"
	"database/sql"
	"errors"

	"anthony.org/task-manager/internal/domain/task"
)

type TaskRepository struct {
	db *sql.DB
}

var _ task.TaskPort = (*TaskRepository)(nil)

func NewTaskRepository(db *sql.DB) *TaskRepository {
	return &TaskRepository{db: db}
}

type rowScanner interface {
	Scan(dest ...any) error
}

func scanTask(s rowScanner) (task.Task, error) {
	var t task.Task
	var priority string
	err := s.Scan(&t.ID, &t.Title, &t.Description, &t.Completed, &priority, &t.CreatedAt, &t.UpdatedAt)
	if err != nil {
		return task.Task{}, err
	}
	t.Priority = task.Priority(priority)
	return t, nil
}

func (r *TaskRepository) Create(ctx context.Context, t task.Task) (task.Task, error) {
	const q = `
		INSERT INTO tasks (title, description, completed, priority, created_at, updated_at)
		VALUES ($1, $2, $3, $4, $5, $6)
		RETURNING id, title, description, completed, priority, created_at, updated_at`
	return scanTask(r.db.QueryRowContext(ctx, q, t.Title, t.Description, t.Completed, string(t.Priority), t.CreatedAt, t.UpdatedAt))
}

func (r *TaskRepository) GetByID(ctx context.Context, id int64) (task.Task, error) {
	const q = `SELECT id, title, description, completed, priority, created_at, updated_at FROM tasks WHERE id = $1`
	t, err := scanTask(r.db.QueryRowContext(ctx, q, id))
	if errors.Is(err, sql.ErrNoRows) {
		return task.Task{}, task.ErrNotFound
	}
	return t, err
}

func (r *TaskRepository) List(ctx context.Context) ([]task.Task, error) {
	rows, err := r.db.QueryContext(ctx, `SELECT id, title, description, completed, priority, created_at, updated_at FROM tasks ORDER BY id DESC`)
	if err != nil {
		return nil, err
	}
	defer rows.Close()

	var tasks []task.Task
	for rows.Next() {
		t, err := scanTask(rows)
		if err != nil {
			return nil, err
		}
		tasks = append(tasks, t)
	}
	return tasks, rows.Err()
}

func (r *TaskRepository) Update(ctx context.Context, t task.Task) (task.Task, error) {
	const q = `
		UPDATE tasks SET title=$1, description=$2, completed=$3, priority=$4, updated_at=$5
		WHERE id=$6
		RETURNING id, title, description, completed, priority, created_at, updated_at`
	updated, err := scanTask(r.db.QueryRowContext(ctx, q, t.Title, t.Description, t.Completed, string(t.Priority), t.UpdatedAt, t.ID))
	if errors.Is(err, sql.ErrNoRows) {
		return task.Task{}, task.ErrNotFound
	}
	return updated, err
}

func (r *TaskRepository) Delete(ctx context.Context, id int64) error {
	res, err := r.db.ExecContext(ctx, `DELETE FROM tasks WHERE id = $1`, id)
	if err != nil {
		return err
	}
	n, err := res.RowsAffected()
	if err != nil || n == 0 {
		if err == nil {
			return task.ErrNotFound
		}
		return err
	}
	return nil
}
