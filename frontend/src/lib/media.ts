const configuredLimit = Number(import.meta.env.VITE_MAX_MEDIA_MIB)

export const maxMediaMiB = Number.isInteger(configuredLimit) && configuredLimit > 0 ? configuredLimit : 5
export const maxMediaBytes = maxMediaMiB * 1024 * 1024
