(function(){
    'use strict';

    var app = angular.module('BijinApp');

    app.factory('evaluationResource', ['$resource', function($resource) {
        return $resource('/enterprise/api/end-job/:jobId/:modelId', { jobId:'@jobId',modelId: '@modelId'},{
          post: {
            method:'POST',
            jobId:'@jobId',
            modelId:'@modelId',
            params: {
                comment: '@comment'
            }
          }
        });
      }]);
})();
