(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.factory('extendWebsiteResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/extend-website', {}, {
            update: {
                method: 'POST',
                url:'/enterprise/api/extend-website/update/:modelId',
                params: {
                    modelId: '@modelId'
                }
            },
            list: {
                method: 'GET',
                url:'/enterprise/api/extend-website/:modelId',
                isArray: true,
                params: {
                    modelId: '@modelId'
                }
            }
        });
    }]);
})();