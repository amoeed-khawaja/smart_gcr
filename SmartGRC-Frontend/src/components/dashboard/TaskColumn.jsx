const TaskColumn = ({ title, tasks, emptyMessage, renderTask }) => {
  return (
    <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-4">
      <h3 className="text-lg font-semibold text-gray-900 mb-4">{title}</h3>
      <div className="space-y-3">
        {tasks.length === 0 ? (
          <div className="text-center py-8 text-gray-500 text-sm">{emptyMessage}</div>
        ) : (
          tasks.map((task) => (
            <div key={task.id}>{renderTask(task)}</div>
          ))
        )}
      </div>
    </div>
  )
}

export default TaskColumn

