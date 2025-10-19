(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('modalResolver', ['$q', 'errorHandler', function($q, errorHandler) {
        return {
            resolve : function(resourceFunction) {
                return function () {
                    var deferred = $q.defer();
                    resourceFunction().$promise.then(function(result) {
                        deferred.resolve(result);
                    }, function(err) {
                        errorHandler.handle(err);
                    });
                    return deferred.promise;
                }
            }
        }
    }]);
})();