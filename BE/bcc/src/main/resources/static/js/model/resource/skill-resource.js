(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('skillResource', ['$resource', function($resource) {
        return $resource('/cast/api/skill/:encId', { encId: '@encId' }, {
            update: {
                method: 'POST',
                url:'/cast/api/skill/update/',
                params: {
                    encId: '@encId'
                }
            },
            validate: { method:'POST', url:'/cast/api/skill/edit/validate' },
            reject: {
                method:'PUT',
                url:'/cast/api/skill/reject/:encId',
                encId:'@encId',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();