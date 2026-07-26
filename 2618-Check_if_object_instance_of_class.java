var checkIfInstanceOf = function(obj, classFunction) {
    if (classFunction == null) {
        return false;
    }

    while (obj != null) {
        let proto = Object.getPrototypeOf(obj);

        if (proto === classFunction.prototype) {
            return true;
        }

        obj = proto;
    }

    return false;
};
