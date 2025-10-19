(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('recommendCastResource', ['$resource', function($resource) {
        return $resource('/client/api/recommend/:id', { id:'@id' }, {
            getPage: { method:'GET', url:'/client/api/recommend/casts/:number/:size' }
        });
    }]);
})();