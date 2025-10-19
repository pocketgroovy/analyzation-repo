(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.factory('skillResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/skill/:encId', { encId: '@encId' }, {
            list: {
                method: 'GET',
                url: '/enterprise/api/skill/:profileCode',
                isArray: true,
                params: {
                    profileCode: '@profileCode'
                }
            },
            update: {
                method: 'POST',
                url:'/enterprise/api/skill/update/',
                params: {
                    encId: '@encId'
                }
            },
            validate: { method:'POST', url:'/enterprise/api/skill/edit/validate' },
            reject: {
                method:'PUT',
                url:'/enterprise/api/skill/reject/:encId',
                encId:'@encId',
                headers: { 'Content-Type': undefined }
            },
            delete: {
                method:'PUT',
                url:'/enterprise/api/skill/reject-new/:encId',
                encId:'@encId',
                headers: { 'Content-Type': undefined }
            }
        });
    }]);
})();