export function isNonEmptyString(value) {
    return typeof value === 'string' && value.trim().length > 0;
}
export function isPositiveNumber(value) {
    return typeof value === 'number' && Number.isFinite(value) && value > 0;
}
//# sourceMappingURL=validators.js.map