(function() {
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('castRecommendResource',["$resource",function($resource){
        return $resource('/client/api/cast-recommend/list',
            {
                get: {method: 'GET'},
                url: '/client/api/cast-recommend/list:jobId',
                jobId: '@jobId',
            }
            );
    }]);
    app.factory('castRecommendDetailResource',["$resource",function($resource){
        return $resource('/client/api/cast-recommend/getCastRecommendDetail', {},
            {
                get : {method: 'GET'},
                url: '/client/api/cast-recommend/getCastRecommendDetail',
                params: {
                    modelId: "@modelId",
                    jobId: "@jobId"
                },
                validate: {
                    method:'POST',
                    isArray:false,
                    url:'/client/api/cast-recommend/createOfferRecommend',
                    transformRequest: function (data) {
                        var formData = new FormData();
                        formData.append("jobId", data.jobId);
                        formData.append("modelId", data.modelId);
                        return formData;
                    },
                    headers: { 'Content-Type': undefined }
                },
            }
        );
    }])
})();