(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('creditResource', ['$resource', function($resource) {
        return $resource('/credit/api', { id:'@id' }, {
            check: { method:'POST', url:'/credit/api/check' }
        });
    }]);
})();