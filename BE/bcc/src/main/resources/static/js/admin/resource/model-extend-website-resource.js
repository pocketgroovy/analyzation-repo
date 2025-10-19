(function(){
	'use strict';

	var app = angular.module('BijinApp');
	app.factory('modelExtendWebsiteResource', ['$resource', function($resource) {
		return $resource('/admin/api/cast/model/website/:id', { id:'@id' }, {
			getWebsites: { method:'GET', url:'/admin/api/cast/model/website/:modelId', modelId:'@modelId' }
			}
		);
	}]);
})();

