/**
 * @param {any} obj
 * @param {any} classFunction
 * @return {boolean}
 */
var checkIfInstanceOf = function(obj, classFunction) {
    // classFunction must actually be a function
    if (typeof classFunction !== 'function') return false;
    
    // primitives (and null/undefined) are never instances of anything
    if (obj === null || obj === undefined) return false;
    
    // ensure obj is treated as an object (handles primitives like numbers/strings)
    obj = Object(obj);
    
    let proto = Object.getPrototypeOf(obj);
    
    while (proto !== null) {
        if (proto === classFunction.prototype) {
            return true;
        }
        proto = Object.getPrototypeOf(proto);
    }
    
    return false;
};