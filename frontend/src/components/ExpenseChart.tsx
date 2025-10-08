'use client'

import { useEffect, useRef } from 'react'

interface ChartData {
  category: string
  amount: number
  color: string
}

interface ExpenseChartProps {
  data: ChartData[]
  title: string
  total: number
}

export default function ExpenseChart({ data, title, total }: ExpenseChartProps) {
  const canvasRef = useRef<HTMLCanvasElement>(null)

  useEffect(() => {
    if (!canvasRef.current || data.length === 0) return

    const canvas = canvasRef.current
    const ctx = canvas.getContext('2d')
    if (!ctx) return

    const centerX = canvas.width / 2
    const centerY = canvas.height / 2
    const radius = Math.min(centerX, centerY) - 80 // More space for labels

    // Clear canvas
    ctx.clearRect(0, 0, canvas.width, canvas.height)

    let currentAngle = -Math.PI / 2 // Start from top

    data.forEach((item, index) => {
      const sliceAngle = (item.amount / total) * 2 * Math.PI

      // Draw main slice
      ctx.beginPath()
      ctx.moveTo(centerX, centerY)
      ctx.arc(centerX, centerY, radius, currentAngle, currentAngle + sliceAngle)
      ctx.closePath()
      ctx.fillStyle = item.color
      ctx.fill()

      // Add border
      ctx.strokeStyle = '#ffffff'
      ctx.lineWidth = 2
      ctx.stroke()

      // Draw label with better positioning
      const labelAngle = currentAngle + sliceAngle / 2
      const labelRadius = radius + 50
      let labelX = centerX + Math.cos(labelAngle) * labelRadius
      let labelY = centerY + Math.sin(labelAngle) * labelRadius

      // Ensure labels stay within canvas bounds
      const padding = 20
      labelX = Math.max(padding, Math.min(canvas.width - padding, labelX))
      labelY = Math.max(padding, Math.min(canvas.height - padding, labelY))

      // Draw label background
      ctx.fillStyle = 'rgba(255, 255, 255, 0.95)'
      ctx.fillRect(labelX - 40, labelY - 15, 80, 30)
      
      // Draw label border
      ctx.strokeStyle = '#e5e7eb'
      ctx.lineWidth = 1
      ctx.strokeRect(labelX - 40, labelY - 15, 80, 30)

      // Draw label text
      ctx.fillStyle = '#374151'
      ctx.font = 'bold 11px Inter, sans-serif'
      ctx.textAlign = 'center'
      ctx.fillText(item.category, labelX, labelY - 2)
      
      ctx.font = '9px Inter, sans-serif'
      ctx.fillStyle = '#6B7280'
      ctx.fillText(`LKR ${item.amount.toFixed(0)}`, labelX, labelY + 8)

      currentAngle += sliceAngle
    })
  }, [data, total])

  return (
    <div className="bg-white rounded-xl shadow-xl p-6 border-t-4 border-primary-500">
      <h3 className="text-xl font-bold text-gray-800 mb-4">{title}</h3>
      <div className="flex items-center justify-center">
        <canvas
          ref={canvasRef}
          width={500}
          height={500}
          className="max-w-full h-auto"
        />
      </div>
      
      {/* Legend */}
      <div className="mt-4 grid grid-cols-2 gap-2">
        {data.map((item, index) => (
          <div key={index} className="flex items-center space-x-2">
            <div 
              className="w-4 h-4 rounded-full"
              style={{ backgroundColor: item.color }}
            ></div>
            <span className="text-sm text-gray-700">{item.category}</span>
            <span className="text-sm font-semibold text-gray-900">
              LKR {item.amount.toFixed(0)}
            </span>
          </div>
        ))}
      </div>
    </div>
  )
}

