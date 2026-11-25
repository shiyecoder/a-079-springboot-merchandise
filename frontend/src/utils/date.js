/**
 * 全局时间格式化函数
 * @param {string|Date} time - 时间字符串或Date对象
 * @param {string} format - 格式化模板，默认 yyyy-MM-dd HH:mm:ss
 * @returns {string} 格式化后的时间字符串
 */
export function formatTime(time, format = 'yyyy-MM-dd HH:mm:ss') {
  if (!time) return ''
  const date = time instanceof Date ? time : new Date(time)
  if (isNaN(date.getTime())) return ''
  const map = {
    'yyyy': date.getFullYear(),
    'MM': String(date.getMonth() + 1).padStart(2, '0'),
    'dd': String(date.getDate()).padStart(2, '0'),
    'HH': String(date.getHours()).padStart(2, '0'),
    'mm': String(date.getMinutes()).padStart(2, '0'),
    'ss': String(date.getSeconds()).padStart(2, '0')
  }
  let result = format
  for (const [key, value] of Object.entries(map)) {
    result = result.replace(key, value)
  }
  return result
}
