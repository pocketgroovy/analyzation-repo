(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('homeSearchResource', ['$resource', function($resource) {
        return $resource('/castlist/api/home/search/:id', { id:'@id' }, {
            getPage: {
                method:'GET',
                url:'/castlist/api/home/search/:urlCode/:number/:size'
            }
        });
    }]);
})();