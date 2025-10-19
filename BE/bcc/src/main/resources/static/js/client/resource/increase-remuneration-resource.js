(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('increaseRemunerationResource', ['$resource', function($resource) {
        return $resource('/client/api/job/remuneration/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/job/remuneration/:id/:number/:size' }
        });
    }]);
})();