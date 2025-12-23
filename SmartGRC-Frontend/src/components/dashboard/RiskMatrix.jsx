const RiskMatrix = ({ data }) => {
  // Create a 5x5 matrix (likelihood 1-5, impact 1-5)
  const matrix = Array(5)
    .fill(null)
    .map(() => Array(5).fill(0))

  // Populate matrix from API data
  data.forEach((cell) => {
    if (cell.likelihood && cell.impact) {
      const row = 5 - cell.impact // Reverse impact (5 is top)
      const col = cell.likelihood - 1 // Likelihood starts at 1
      if (row >= 0 && row < 5 && col >= 0 && col < 5) {
        matrix[row][col] = cell.count || 0
      }
    }
  })

  const getRiskLevel = (likelihood, impact) => {
    const score = likelihood * impact
    if (score >= 20) return { label: 'Very High', color: 'bg-red-800', textColor: 'text-white' }
    if (score >= 12) return { label: 'High', color: 'bg-red-600', textColor: 'text-white' }
    if (score >= 6) return { label: 'Medium', color: 'bg-orange-500', textColor: 'text-white' }
    return { label: 'Low', color: 'bg-green-500', textColor: 'text-white' }
  }

  return (
    <div className="bg-white rounded-lg shadow-sm border border-gray-200 p-6">
      <div className="mb-4">
        <h3 className="text-lg font-semibold text-gray-900">Asset Based Risks Matrix</h3>
        <p className="text-sm text-gray-600 mt-1">
          Risks grouped by their threshold classification at the analysis and treatment stages.
        </p>
      </div>

      <div className="overflow-x-auto">
        <div className="inline-block">
          {/* Header Row */}
          <div className="flex mb-2">
            <div className="w-20"></div>
            {[1, 2, 3, 4, 5].map((likelihood) => (
              <div
                key={likelihood}
                className="w-20 text-center text-xs font-semibold text-gray-700"
              >
                L{likelihood}
              </div>
            ))}
          </div>

          {/* Matrix Rows */}
          {matrix.map((row, impactIndex) => {
            const impact = 5 - impactIndex
            return (
              <div key={impact} className="flex mb-2">
                <div className="w-20 flex items-center justify-end pr-2 text-xs font-semibold text-gray-700">
                  I{impact}
                </div>
                {row.map((count, likelihoodIndex) => {
                  const likelihood = likelihoodIndex + 1
                  const riskLevel = getRiskLevel(likelihood, impact)
                  return (
                    <div
                      key={`${likelihood}-${impact}`}
                      className={`risk-cell ${riskLevel.color} ${riskLevel.textColor} ${
                        count > 0 ? 'ring-2 ring-offset-2 ring-gray-300' : ''
                      }`}
                      title={`Likelihood: ${likelihood}, Impact: ${impact}, Count: ${count}`}
                    >
                      {count > 0 ? (
                        <div className="text-center">
                          <div className="font-bold">{count}</div>
                          <div className="text-[10px]">{riskLevel.label}</div>
                        </div>
                      ) : (
                        <div className="text-[10px] opacity-75">{riskLevel.label}</div>
                      )}
                    </div>
                  )
                })}
              </div>
            )
          })}
        </div>
      </div>

      {/* Legend */}
      <div className="mt-4 flex gap-4 text-xs">
        <div className="flex items-center gap-2">
          <div className="w-4 h-4 bg-green-500 rounded"></div>
          <span>Low (1-5)</span>
        </div>
        <div className="flex items-center gap-2">
          <div className="w-4 h-4 bg-orange-500 rounded"></div>
          <span>Medium (6-11)</span>
        </div>
        <div className="flex items-center gap-2">
          <div className="w-4 h-4 bg-red-600 rounded"></div>
          <span>High (12-19)</span>
        </div>
        <div className="flex items-center gap-2">
          <div className="w-4 h-4 bg-red-800 rounded"></div>
          <span>Very High (20+)</span>
        </div>
      </div>
    </div>
  )
}

export default RiskMatrix

