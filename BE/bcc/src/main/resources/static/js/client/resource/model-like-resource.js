(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('modelLikeResource', ['$resource', function($resource) {
        return $resource('client/api/model-like',{}, {
            getPage: { method:'GET', url:'client/api/model-like/:number/:size' },
            update: {
                method:'PUT',
                url:'client/api/model-like',
                params: {
                    status: '@status',
                    modelIds: '@modelIds'
                }}
        });
    }])

    .factory('modelLikeDeleteResource', ['$resource', function($resource) {
        return $resource('client/api/model-like',{}, {
            getPage: { method:'GET', url:'client/api/model-like/:number/:size' },
            likeDelete: {
                method:'PUT',
                url:'client/api/model-like',
                params: {
                    status: '@status',
                    modelIds: '@modelIds'
                }}
        });
    }]);

})();
