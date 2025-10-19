(function(){
    'use strict';

    var app = angular.module('BijinApp');

    app.factory('reportResource', ['$resource', function($resource) {
        return $resource('/client/api/end-job/:jobId', { jobId:'@jobId' }, {
            getPage: { method:'GET', url:'/client/api/end-job/:jobId/:number/:size' },
            getList: { method:'GET', isArray: true, url:'/client/api/end-job/:jobId' },
            getResource: {
               method:'GET',
               url:'/client/api/end-job/:jobId/:modelId',// /client/api/end-job/:reportId
               jobId:'@jobId',
               params: {
                   modelId: '@modelId',
                   status: '@status'
               }
            },
            put: {
              method:'PUT',
              jobId:'@jobId',
              isArray: true,
              params: {
                  id: '@id',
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
