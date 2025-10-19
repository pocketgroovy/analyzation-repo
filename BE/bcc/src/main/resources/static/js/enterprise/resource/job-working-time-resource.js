(function () {
  'use strict';

  var app = angular.module('BijinApp');
  app.factory('jobWorkingTimeEnterpriseResource', ['$resource', function ($resource) {
    return $resource('/enterprise/api/operation_detail/:jobId/:modelId', { jobId: '@jobId', modelId: '@modelId' }, {
      getDetail: { method: 'GET', url: '/enterprise/api/operation_detail/:jobId/:modelId' }
    });
  }]);
})();
