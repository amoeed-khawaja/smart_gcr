import { useState, useEffect } from 'react'
import { format, formatDistanceToNow } from 'date-fns'
import { dashboardAPI } from '../services/api'
import TaskColumn from '../components/dashboard/TaskColumn'
import RiskMatrix from '../components/dashboard/RiskMatrix'

const Dashboard = () => {
  const [heatmapData, setHeatmapData] = useState([])
  const [loading, setLoading] = useState(true)
  const [reportTime, setReportTime] = useState(new Date())

  useEffect(() => {
    loadDashboardData()
    // Refresh data every 6 hours as mentioned in the screenshot
    const interval = setInterval(() => {
      loadDashboardData()
      setReportTime(new Date())
    }, 6 * 60 * 60 * 1000)
    
    return () => clearInterval(interval)
  }, [])

  const loadDashboardData = async () => {
    try {
      const [heatmap] = await Promise.all([
        dashboardAPI.getHeatmap(),
      ])
      setHeatmapData(heatmap.data || [])
    } catch (error) {
      console.error('Failed to load dashboard data:', error)
    } finally {
      setLoading(false)
    }
  }

  // Mock task data - In a real app, this would come from an API
  const expiredTasks = [
    {
      id: 1,
      title: 'Manageable Switch placement',
      reviewType: 'Internal Control Audit',
      expiredDays: 1,
      icon: '🔌',
    },
    {
      id: 2,
      title: 'Operational and Configuration Errors',
      reviewType: 'Asset Risk Review',
      expiredWeeks: 3,
      expiredDays: 1,
      icon: '⚠️',
    },
    {
      id: 3,
      title: 'Inadequate Cooling and Thermal issues',
      reviewType: 'Asset Risk Review',
      expiredWeeks: 3,
      expiredDays: 1,
      icon: '🌡️',
    },
    {
      id: 4,
      title: 'Outdated Firmware and Software',
      reviewType: 'Asset Risk Review',
      expiredWeeks: 3,
      expiredDays: 1,
      icon: '💾',
    },
    {
      id: 5,
      title: 'Hardware Component Failure',
      reviewType: 'Asset Risk Review',
      expiredWeeks: 2,
      expiredDays: 1,
      icon: '🔧',
    },
  ]

  const todayTasks = []

  const futureTasks = [
    {
      id: 6,
      title: 'Asset Tagging System',
      reviewType: 'Asset Review',
      dueDays: 3,
      icon: '🏷️',
    },
    {
      id: 7,
      title: 'itfolder_replica',
      reviewType: 'Asset Review',
      dueWeeks: 1,
      dueDays: 2,
      icon: '📁',
    },
    {
      id: 8,
      title: 'Softronics-test',
      reviewType: 'Asset Review',
      dueWeeks: 1,
      dueDays: 2,
      icon: '🧪',
    },
    {
      id: 9,
      title: 'FG Machine-p-54',
      reviewType: 'Asset Review',
      dueWeeks: 1,
      dueDays: 2,
      icon: '⚙️',
    },
    {
      id: 10,
      title: 'SIEM_Wazuh',
      reviewType: 'Asset Review',
      dueWeeks: 1,
      dueDays: 2,
      icon: '🛡️',
    },
  ]

  if (loading) {
    return (
      <div className="flex items-center justify-center h-full">
        <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary-600"></div>
      </div>
    )
  }

  return (
    <div className="space-y-6">
      {/* Report Time Info */}
      <div className="bg-yellow-50 border border-yellow-200 rounded-lg p-3 text-sm text-yellow-800">
        The report rendered on {format(reportTime, 'do MMMM yyyy')} at{' '}
        {format(reportTime, 'HH:mm')}, loaded from the cache, data can be maximum 6 hours old,{' '}
        <button
          onClick={loadDashboardData}
          className="text-yellow-900 underline hover:text-yellow-700"
        >
          reload
        </button>
      </div>

      {/* Community Install Message */}
      <div className="bg-blue-50 border border-blue-200 rounded-lg p-4">
        <p className="text-blue-800">
          <strong>This is a community install</strong> - this dashboard has limited charts. Upgrade
          to enterprise for more chart options and support this project!
        </p>
      </div>

      {/* Task Columns */}
      <div className="grid grid-cols-3 gap-6">
        <TaskColumn
          title="Expired Tasks"
          tasks={expiredTasks}
          emptyMessage="No expired tasks"
          renderTask={(task) => (
            <div className="task-card">
              <div className="flex items-start gap-3">
                <span className="text-2xl">{task.icon}</span>
                <div className="flex-1">
                  <h4 className="font-semibold text-gray-900 mb-1">{task.title}</h4>
                  <p className="text-sm text-gray-600 mb-2">{task.reviewType}</p>
                  <p className="text-xs text-red-600">
                    {task.expiredWeeks && `${task.expiredWeeks} week${task.expiredWeeks > 1 ? 's' : ''}, `}
                    {task.expiredDays} day{task.expiredDays !== 1 ? 's' : ''} ago
                  </p>
                </div>
              </div>
            </div>
          )}
        />

        <TaskColumn
          title="Today Tasks"
          tasks={todayTasks}
          emptyMessage="No tasks to show here"
          renderTask={(task) => (
            <div className="task-card">
              <div className="flex items-start gap-3">
                <span className="text-2xl">{task.icon}</span>
                <div className="flex-1">
                  <h4 className="font-semibold text-gray-900 mb-1">{task.title}</h4>
                  <p className="text-sm text-gray-600">{task.reviewType}</p>
                </div>
              </div>
            </div>
          )}
        />

        <TaskColumn
          title="Future Tasks"
          tasks={futureTasks}
          emptyMessage="No future tasks"
          renderTask={(task) => (
            <div className="task-card">
              <div className="flex items-start gap-3">
                <span className="text-2xl">{task.icon}</span>
                <div className="flex-1">
                  <h4 className="font-semibold text-gray-900 mb-1">{task.title}</h4>
                  <p className="text-sm text-gray-600 mb-2">{task.reviewType}</p>
                  <p className="text-xs text-blue-600">
                    {task.dueWeeks && `${task.dueWeeks} week${task.dueWeeks > 1 ? 's' : ''}, `}
                    {task.dueDays} day{task.dueDays !== 1 ? 's' : ''}
                  </p>
                </div>
              </div>
            </div>
          )}
        />
      </div>

      {/* Risk Matrix */}
      <RiskMatrix data={heatmapData} />
    </div>
  )
}

export default Dashboard

