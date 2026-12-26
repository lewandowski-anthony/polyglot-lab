package task

import (
	"errors"
	"strings"
	"time"
)

var (
	ErrEmptyTitle      = errors.New("task title cannot be empty")
	ErrTitleTooLong    = errors.New("task title cannot exceed 255 characters")
	ErrInvalidPriority = errors.New("invalid task priority")
)

type Priority string

const (
	PriorityLow    Priority = "LOW"
	PriorityMedium Priority = "MEDIUM"
	PriorityHigh   Priority = "HIGH"
)

func (p Priority) IsValid() bool {
	switch p {
	case PriorityLow, PriorityMedium, PriorityHigh:
		return true
			default:
		return false
	}
}

type Task struct {
	ID          int64
	Title       string
	Description string
	Completed   bool
	Priority    Priority
	CreatedAt   time.Time
	UpdatedAt   time.Time
}

func NewTask(title, description string, priority Priority) (Task, error) {
	trimmedTitle := strings.TrimSpace(title)
	if trimmedTitle == "" {
		return Task{}, ErrEmptyTitle
	}
	if len([]rune(trimmedTitle)) > 255 {
		return Task{}, ErrTitleTooLong
	}

	if priority == "" {
		priority = PriorityMedium
	} else if !priority.IsValid() {
		return Task{}, ErrInvalidPriority
	}

	now := time.Now().UTC()
	return Task{
		Title:       trimmedTitle,
		Description: description,
		Completed:   false,
		Priority:    priority,
		CreatedAt:   now,
		UpdatedAt:   now,
	}, nil
}
