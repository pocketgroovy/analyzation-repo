(function(){
    'use strict';

    var app = angular.module('BijinApp');

    app.factory('reportResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/end-job/:jobId', { jobId:'@jobId' }, {
            getPage: { method:'GET', url:'/enterprise/api/job/report/:jobToken' },
            getList: { method:'GET', isArray: true, url:'/enterprise/api/end-job/:jobId' },
            getResource: {
               method:'GET',
               url:'/enterprise/api/end-job/:jobId/:modelId',
               jobId:'@jobId',
               params: {
                   modelId: '@modelId',
                   status: '@status'
               }
            },
            post: {
              method:'POST',
              jobId:'@jobId',
              isArray: true,
              params: {
                  modelId: '@modelId',
                  evaluation: '@evaluation',
                  status: '@status',
                  orderId: '@orderId'
              }
            }
        });
    }]);
})();
