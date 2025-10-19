(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.factory('castAcknowledgmentResource',["$resource",function($resource){
        return $resource('/enterprise/api/acknowledgment/:id', { id:'@id' },{
            update: {
                method:'PUT',
                url:'/enterprise/api/acknowledgment/:id',
                id:'@id',
                params: {
                    status: '@status'
                },
                headers: { 'Content-Type': undefined }
            }
        });
    }])
    .factory('checkCancelJobResource',["$resource",function($resource){
        return $resource('/enterprise/api/job/cancel/check',{}, {
            getPage: { method:'GET', url:'/enterprise/api/job/cancel/check?jobId=:jobId&modelId=:modelId' },
        });
      }]);
})();